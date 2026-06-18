# Resultados del experimento

Plantilla y **resultados reales** de `stress-test.js` contra cada enfoque.
El experimento es determinista en su diseño (1000 VUs, 1000 retiros de 1 unidad,
saldo inicial 1000) y su éxito se mide por una sola variable: **¿el saldo final es exactamente 0?**

## Cómo correrlo

```bash
# 1. Levantar infraestructura (PostgreSQL + ambas apps)
docker compose up -d --build

# 2. Esperar a que ambas apps escuchen (sanity check)
curl -s http://localhost:8080/cuentas/1 || true
curl -s http://localhost:8081/cuentas/1 || true

# 3. Stress test contra el enfoque NAIVE (puerto 8080)
docker run --rm --network host -i grafana/k6 run - < load-tests/stress-test.js \
  -e BASE_URL=http://localhost:8080

# 4. Stress test contra el enfoque ARCHITECT (puerto 8081)
docker run --rm --network host -i grafana/k6 run - < load-tests/stress-test.js \
  -e BASE_URL=http://localhost:8081
```

> Cada corrida llama automáticamente a `POST /admin/seed` para resetear el saldo a 1000,
> así que se puede correr una y otra vez sin ensuciar estado.

## Tabla comparativa real

| Métrica                  | ai-default-approach (naive) | architect-approach (DDD) |
|--------------------------|-----------------------------|--------------------------|
| HTTP 200 recibidos       | 1000                        | 1000                     |
| HTTP 409 recibidos       | 0                           | 6635                     |
| Reintentos ejecutados    | 0                           | 6635                     |
| **Saldo final**          | **913 (perdió 87)**         | **0 (exacto)**           |
| `saldo_final_correcto`   | 0 (threshold FAIL)          | 1 (threshold PASS)       |
| Duración del test        | ~3.7s                       | ~6.3s                    |

El naive respondió `200 OK` a las 1000 peticiones y **perdió 87 euros en menos de 4 segundos**
sin registrar una sola colisión. El architect detectó **6635 colisiones**, las reportó como
`409 Conflict`, las resolvió con reintentos, y terminó con saldo **exactamente 0**.

## Por qué el naive "parece" funcionar y está roto

El enfoque naive hace:

```java
Cuenta c = repo.findById(id);
c.setSaldo(c.getSaldo() - monto);
repo.save(c);
```

Sin `@Version`, Hibernate emite `UPDATE cuenta SET saldo=? WHERE id=?` **sin chequear** si el
saldo cambió entre el `findById` y el `save`. Bajo READ COMMITTED (default de PostgreSQL),
dos transacciones leen el mismo saldo, computan sobre el valor viejo, y la segunda **pisa**
el resultado de la primera. El retiro se pierde silenciosamente: HTTP 200, saldo incorrecto.

## Por qué el DDD gana

El aggregate `CuentaBancaria` es inmutable: `retirar()` devuelve una nueva instancia.
La infraestructura mapea el cambio a una entidad JPA con `@Version`, por lo que Hibernate
emite `UPDATE cuenta SET saldo=?, version=version+1 WHERE id=? AND version=?`. Si otra
transacción ganó, `version` ya cambió → 0 filas afectadas → `OptimisticLockingFailureException`
→ la API responde **409 Conflict** y el cliente (k6) reintenta. El sistema **detecta y
resuelve** la contención en vez de perder datos. Los 6635 reintentos son la prueba: cada uno
fue una colisión real que el sistema atrapó en vez de pisar.

## Salidas reales de k6

### ai-default-approach (naive)

```
=== EXPERIMENTO WALLET ===
App target: http://localhost:8080
Saldo inicial: 1000
Retiros a ejecutar: 1000 x 1

running (0m03.7s), 0000/1000 VUs, 1000 complete and 0 interrupted iterations

=== RESULTADO ===
Saldo inicial: 1000
Saldo final:   913
Esperado:      0

[SUMMARY] retiros_ok=1000 reintentos_409=0 saldo_final_correcto=0
thresholds on metrics 'saldo_final_correcto' have been crossed   <-- FAIL
```

### architect-approach (DDD)

```
=== EXPERIMENTO WALLET ===
App target: http://localhost:8081
Saldo inicial: 1000
Retiros a ejecutar: 1000 x 1

running (0m06.3s), 0000/1000 VUs, 1000 complete and 0 interrupted iterations

=== RESULTADO ===
Saldo inicial: 1000
Saldo final:   0
Esperado:      0

[SUMMARY] retiros_ok=1000 reintentos_409=6635 saldo_final_correcto=1
(no se cruzó ningún threshold)                                     <-- PASS
```

## Entorno de la corrida

- Host: Linux, Docker 29.5.1
- PostgreSQL 16 (alpine), aislamiento por defecto (READ COMMITTED)
- k6 `grafana/k6:latest` corriendo con `--network host`
- Java 21 (eclipse-temurin), Spring Boot 3.4.5
- Fecha: 2026-06-18
