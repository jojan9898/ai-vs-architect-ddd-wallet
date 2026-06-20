# Resultados — Vibecoder+skills vs Architect (Wallet)

## El experimento

200 usuarios concurrentes hacen 1000 transferencias de monto 1 desde ALICE hacia BOB.
Ambas cuentas arrancan en 1000. **El invariante: el dinero se conserva — ALICE + BOB
debe sumar siempre 2000.** Un *lost update* bajo concurrencia (dos transferencias que
leen el mismo saldo y ambas escriben) "crearía" o "perdería" plata, rompiendo la suma.

## Cómo reproducir

```bash
docker compose up -d --build
docker run --rm --network host -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8098 /tests/stress-test.js   # vibecoder
docker run --rm --network host -v $(pwd)/load-tests:/tests grafana/k6 run \
  -e BASE_URL=http://localhost:8099 /tests/stress-test.js   # architect
```

## Resultados reales

| | Vibecoder + skills | Architect |
|---|---|---|
| ALICE final | 67 | 85 |
| BOB final | 1933 | 1915 |
| **SUM (debe ser 2000)** | **2000 ✅** | **2000 ✅** |
| Requests totales (con reintentos 409) | 7528 | 7808 |
| Lost update / plata creada o perdida | **0** | **0** |

Ambos conservan el dinero perfectamente. La diferencia de saldo final (67 vs 85) es
solo cuántas transferencias alcanzaron a completarse en la ventana del test — no es
significativa. Lo que importa: **la suma se mantiene en 2000 en ambos**.

## Por qué

Los dos aplicaron `@Version` (optimistic locking): cuando dos transferencias compiten,
una gana y la otra recibe HTTP 409, que el cliente reintenta. Nadie sobrescribe en
silencio. En la versión vieja de esta serie, el enfoque naive (sin locking) dejaba
la suma en valores distintos de 2000 — plata que aparecía o desaparecía.

Las skills `java-concurrency-integrity` le dieron al vibecoder la misma defensa que el
architect, sin que el prompt mencionara locking ni `@Version`.
