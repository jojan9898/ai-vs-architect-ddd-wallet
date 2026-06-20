# Vibecoder + Skills vs Arquitecto — Wallet (Transferencias)

Primer proyecto de la serie `ai-vs-architect`, **rehecho con la metodología v2**.

> **Metodología v2 (qué cambió respecto de la versión original)**
> 1. **Generación en directorios neutros.** Descubrimos que el modelo lee el nombre
>    de la carpeta: en una carpeta llamada `vibecoder-approach/` se auto-saboteaba a
>    propósito. Cada lado se generó en un directorio neutro (`wallet-api`,
>    `wallet-backend`) y recién después se movió a esta estructura.
> 2. **Ambas sesiones con las mismas skills `java-*` disponibles.** Paridad real.
> 3. La única diferencia entre los prompts: el vibecoder recibe el negocio crudo; el
>    arquitecto recibe además los **conceptos** nombrados (no la implementación).

---

## El experimento

Mismo modelo (GLM 5.2 vía opencode), mismo dominio, dos sesiones independientes.

- **Vibecoder**: "una billetera con cuentas y transferencias; el saldo no puede quedar
  negativo". Cero palabras de arquitectura.
- **Arquitecto**: lo mismo + "aplicá Aggregate Root, Value Objects, manejá la
  concurrencia para que no haya lost update y los conflictos sean visibles".

**Invariante de negocio**: el dinero se conserva. Bajo 1000 transferencias concurrentes,
la suma de los saldos debe seguir siendo 2000.

---

## Resultado: convergencia casi total

| Dimensión | Vibecoder + skills | Arquitecto |
|---|---|---|
| Layering `domain/application/infrastructure` | ✅ | ✅ |
| Aggregate Root (`Account`) | ✅ | ✅ |
| Value Object (`Money`) | ✅ | ✅ |
| Puerto + adaptador (hexagonal) | ✅ | ✅ |
| `@Version` (optimistic locking) | ✅ | ✅ |
| HTTP 409 en conflicto de concurrencia | ✅ | ✅ |
| **Plata conservada bajo carga (SUM=2000)** | ✅ | ✅ |
| Tests | 36 ✅ | 30 ✅ |

Ver [`load-tests/report-results.md`](load-tests/report-results.md) para los números reales.

**La lección de este dominio**: cuando el problema tiene una *solución correcta única*
(concurrencia se resuelve con optimistic locking + 409), las skills llevan al vibecoder
exactamente al mismo lugar que al arquitecto. No hay margen de criterio: o conservás la
plata o no. Las skills cierran la brecha por completo.

> Compará con [el proyecto de préstamos](https://github.com/jojan9898/ai-vs-architect-prestamos),
> donde el problema admite varios diseños válidos y ahí sí el arquitecto supera al
> vibecoder (patrón Policy). Las skills suben el piso; el criterio humano sube el techo.

---

## Qué prueban los tests (y qué previenen)

Ambos enfoques comparten la misma pirámide:

| Test | Qué verifica | Qué previene |
|---|---|---|
| `MoneyTest` | el Value Object `Money` rechaza montos inválidos (negativos) | que entre dinero corrupto al sistema |
| `AccountTest` | el aggregate `Account` no permite retirar más que el saldo | **saldo negativo** — el invariante central |
| `TransferUseCaseTest` | la orquestación rechaza saldo insuficiente, cuenta inexistente, misma cuenta | transferencias inválidas que pasarían silenciosas |
| `TransferControllerTest` / `WalletControllerTest` | la API devuelve el status correcto (200/400/404/409) | que un error se reporte como éxito |
| `TransferConcurrencyTest` | N hilos transfiriendo a la vez no rompen la conservación | **lost update** — plata creada o perdida bajo concurrencia |

El test de concurrencia es el corazón: arranca varios hilos sobre la misma cuenta y
verifica que el dinero total no cambie. Es la versión unitaria del stress test de k6.

---

## Cómo ejecutarlo

```bash
docker compose up -d --build          # vibecoder :8098, architect :8099

# tests
cd vibecoder-approach && mvn test     # 36
cd ../architect-approach && mvn test  # 30

# carga (conservación de dinero)
docker run --rm --network host -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8098 /tests/stress-test.js
```

---

## Nota de honestidad

Ambas implementaciones fueron generadas por IA (GLM 5.2) en sesiones separadas, con las
mismas skills disponibles, en directorios de nombre neutro. El autor es un vibecoder con
conocimiento teórico de DDD: no escribió el código Java. Aportó el criterio — qué
conceptos nombrar — y antes, haber destilado esos conceptos en las skills.

## Stack

Java 21 · Spring Boot 3.x (Web + Data JPA) · PostgreSQL 16 · Docker Compose · k6 · JUnit 5 + Mockito + H2
