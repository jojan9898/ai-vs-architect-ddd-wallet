# Resultados del experimento

Plantilla para registrar la salida de `stress-test.js` contra cada enfoque.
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

## Tabla comparativa esperada

| Métrica                  | ai-default-approach (naive) | architect-approach (DDD) |
|--------------------------|-----------------------------|--------------------------|
| HTTP 200 recibidos       | 1000                        | 1000                     |
| HTTP 409 recibidos       | 0                           | > 0 (variable)           |
| Reintentos ejecutados    | 0                           | > 0                      |
| **Saldo final**          | **!= 0 (típicamente 200-600)** | **exactamente 0**     |
| `saldo_final_correcto`   | 0 (threshold FAIL)          | 1 (threshold PASS)       |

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
resuelve** la contención en vez de perder datos.

## Capturas / salidas reales

_Pegar acá la salida de `k6 run` para cada enfoque una vez ejecutado._

### ai-default-approach

```
(Pegar stdout de k6)
```

### architect-approach

```
(Pegar stdout de k6)
```
