# ai-vs-architect-ddd-wallet

> **¿Puede la IA generar código correcto por defecto?** Este repositorio responde con datos:
> dos implementaciones de la misma billetera digital, sometidas a la misma prueba de carga
> con 1000 usuarios concurrentes. Una **pierde dinero sin enterarse**. La otra **detecta la
> contención, la reporta y la resuelve**.

Este es un experimento didáctico para demostrar —con números, no con opiniones— por qué
**el diseño importa más que la fuerza bruta** al construir sistemas que deben ser correctos
bajo concurrencia.

---

## El experimento en una frase

> 1000 usuarios retiran 1 unidad, simultáneamente, de una cuenta con saldo 1000.
> El saldo final **debe** ser `0`. Si no lo es, el sistema **perdió dinero**.

| Enfoque               | Saldo final | HTTP 200 | HTTP 409 | ¿Correcto? |
|-----------------------|-------------|----------|----------|------------|
| `ai-default-approach` | **!= 0**    | 1000     | 0        | **NO**     |
| `architect-approach`  | **0**       | 1000     | > 0      | **SI**     |

El naive responde `200 OK` a todo y queda callado mientras pierde updates. El DDD responde
mayormente `200`, pero ante colisión devuelve `409 Conflict` y obliga a reintentar: el
problema queda **visible y controlado**.

---

## Stack tecnológico

| Capa                | Tecnología                            |
|---------------------|---------------------------------------|
| Lenguaje            | Java 21 (LTS)                         |
| Framework           | Spring Boot 3.4 (Web + Data JPA)      |
| Base de datos       | PostgreSQL 16                         |
| Pruebas de carga    | k6 (Grafana), corrida vía Docker      |
| Empaquetado         | Docker + Docker Compose               |
| CI                  | GitHub Actions (`mvn verify`)         |

Todo el stack es **open source**, corre dentro de Docker y no requiere instalar nada en el
sistema operativo host (salvo Docker).

---

## Estructura del repositorio

```
ai-vs-architect-ddd-wallet/
├── .github/workflows/ci.yml        # CI: compila y testa ambos módulos
├── ai-default-approach/            # La "víctima": saldo Double, sin @Version
│   ├── src/main/java/com/wallet/
│   │   ├── Cuenta.java             # Entidad con Double saldo
│   │   ├── CuentaService.java      # findById → setSaldo → save (lost update)
│   │   └── ...
│   ├── Dockerfile
│   └── pom.xml
├── architect-approach/             # La "robusta": DDD + @Version
│   ├── src/main/java/com/wallet/
│   │   ├── domain/                 # Puro Java: CuentaBancaria (Aggregate), Dinero (VO)
│   │   ├── application/            # Casos de uso (RetirarUseCase, ...)
│   │   └── infrastructure/         # JPA con @Version, controllers, exception handler → 409
│   ├── Dockerfile
│   └── pom.xml
├── load-tests/
│   ├── stress-test.js              # k6: 1000 VUs, 1000 iteraciones, reintento en 409
│   └── report-results.md           # Plantilla + resultados reales
├── docker-compose.yml              # PostgreSQL + las dos apps
└── README.md
```

---

## Cómo reproducir el experimento

### Requisitos

- Docker + Docker Compose
- (Opcional) Java 21 y Maven, solo para compilar fuera de Docker

### Paso a paso

```bash
# 1. Levantar PostgreSQL 16 + las dos aplicaciones
docker compose up -d --build

# 2. Esperar a que ambas apps arranquen (~20-30s la primera vez)
docker compose logs -f app-naive app-architect

# 3. Stress test contra el enfoque NAIVE (esperado: saldo final != 0)
docker run --rm --network host -i grafana/k6 run - \
  -e BASE_URL=http://localhost:8080 \
  < load-tests/stress-test.js

# 4. Stress test contra el enfoque ARCHITECT (esperado: saldo final = 0)
docker run --rm --network host -i grafana/k6 run - \
  -e BASE_URL=http://localhost:8081 \
  < load-tests/stress-test.js
```

Cada corrida reinicia el saldo a 1000 llamando a `POST /admin/seed`, así que se puede
repetir cuantas veces se quiera.

### Endpoints expuestos

| Método | Ruta                  | Descripción                                   |
|--------|-----------------------|-----------------------------------------------|
| POST   | `/admin/seed`         | Resetea la cuenta 1 a saldo 1000              |
| POST   | `/cuentas/{id}/retiro`| Body `{"monto": 1}` → retira de la cuenta     |
| GET    | `/cuentas/{id}`       | Devuelve `{"id":1,"saldo":...}`               |

- Naive app: `http://localhost:8080`
- Architect app: `http://localhost:8081`

---

## Qué demuestra cada enfoque

### `ai-default-approach` (lo que genera una IA por defecto)

```java
@Transactional
public void retirar(Long id, Double monto) {
    Cuenta c = repo.findById(id).orElseThrow();
    if (c.getSaldo() < monto) throw new SaldoInsuficienteException(id);
    c.setSaldo(c.getSaldo() - monto);
    repo.save(c);
}
```

Parece correcto. Pasa todos los tests unitarios. **Pero**: sin `@Version`, Hibernate emite
`UPDATE cuenta SET saldo=? WHERE id=?` sin verificar si el registro cambió desde que se leyó.
Bajo la isolación por defecto de PostgreSQL (READ COMMITTED), dos transacciones leen el mismo
saldo, computan sobre un valor ya obsoleto, y la segunda **pisa** a la primera. Resultado:
retiros que se evaporan en silencio. El sistema reporta 1000 éxitos y pierde cientos de euros.

### `architect-approach` (diseño consciente con DDD)

```java
public final class CuentaBancaria {            // Aggregate Root inmutable
    public CuentaBancaria retirar(Dinero monto) {
        if (!saldo.mayorOIgual(monto)) throw new SaldoInsuficienteException(...);
        return new CuentaBancaria(id, titular, saldo.restar(monto), version);
    }
}
```

- **`Dinero`** es un `record` inmutable con escala fija de 2 decimales (no `Double`, que
  pierde precisión en cálculos monetarios).
- **`CuentaBancaria`** protege sus invariantes: no se puede construir un estado inválido.
- La infraestructura mapea a una entidad JPA con `@Version`, de modo que Hibernate emite
  `UPDATE ... WHERE id=? AND version=?`. Si otra transacción ganó, `0` filas afectadas →
  `OptimisticLockingFailureException`.
- El `GlobalExceptionHandler` traduce esa excepción a **HTTP 409 Conflict**.
- El cliente (`k6`) reintenta de forma transparente. El resultado: 1000 retiros exitosos,
  saldo final exactamente `0`, y una columna `reintentos_409` que **evidencia** cuántas veces
  el sistema detectó y resolvió la contención.

---

## Lecciones

1. **"Compila y pasa los tests" no significa "es correcto".** Los bugs de concurrencia no
   aparecen en tests secuenciales. Se necesitan pruebas de carga reales para exponerlos.
2. **Los objetos de valor inmutables evitan categorías enteras de bugs.** `Double` para
   dinero es un defecto de nacimiento; `BigDecimal` con escala fija, no.
3. **El Aggregate Root existe para proteger invariantes.** Sacar dinero de una cuenta no es
   "updatear un campo"; es una transición de estado que el dominio debe validar.
4. **El bloqueo optimista no oculta la contención: la hace explícita.** Un `409` es
   información. Un `200` con saldo incorrecto es una mentira silenciosa.
5. **La diferencia entre los dos enfoques no es de líneas de código: es de modelo.** La IA
   puede escribir las mismas líneas; lo que cambia es saber **qué** pedirle.

---

## Licencia

MIT. Usalo, forkealo, enseñalo.
