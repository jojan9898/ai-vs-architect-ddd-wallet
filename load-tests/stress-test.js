import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const CUENTA_ID = __ENV.CUENTA_ID || '1';
const MONTO = Number(__ENV.MONTO || '1');
const MAX_INTENTOS = 50;

export const reintentos409 = new Counter('reintentos_409');
export const retirosOk = new Counter('retiros_ok');
export const retirosFallados = new Counter('retiros_fallados');
export const saldoFinalCorrecto = new Counter('saldo_final_correcto');

export const options = {
  scenarios: {
    retiros_concurrentes: {
      executor: 'shared-iterations',
      vus: 1000,
      iterations: 1000,
      maxDuration: '1m',
    },
  },
  thresholds: {
    retiros_ok: ['count==1000'],
    saldo_final_correcto: ['count==1'],
  },
};

export function setup() {
  http.post(`${BASE_URL}/admin/seed`);
  const res = http.get(`${BASE_URL}/cuentas/${CUENTA_ID}`);
  const saldoInicial = Number(res.json('saldo'));
  console.log(`\n=== EXPERIMENTO WALLET ===`);
  console.log(`App target: ${BASE_URL}`);
  console.log(`Saldo inicial: ${saldoInicial}`);
  console.log(`Retiros a ejecutar: 1000 x ${MONTO}`);
  console.log(`==========================\n`);
  return { saldoInicial };
}

export default function () {
  const body = JSON.stringify({ monto: MONTO });
  const params = { headers: { 'Content-Type': 'application/json' } };

  for (let intento = 1; intento <= MAX_INTENTOS; intento++) {
    const res = http.post(`${BASE_URL}/cuentas/${CUENTA_ID}/retiro`, body, params);

    if (res.status === 200) {
      retirosOk.add(1);
      return;
    }
    if (res.status === 409) {
      reintentos409.add(1);
      sleep(Math.random() * 0.005);
      continue;
    }

    check(res, {
      'sin_status_inesperado': (r) => r.status === 200 || r.status === 409,
    }, res);
    retirosFallados.add(1);
    return;
  }

  retirosFallados.add(1);
}

export function teardown(setupData) {
  const res = http.get(`${BASE_URL}/cuentas/${CUENTA_ID}`);
  const saldoFinal = Number(res.json('saldo'));

  console.log(`\n=== RESULTADO ===`);
  console.log(`Saldo inicial: ${setupData.saldoInicial}`);
  console.log(`Saldo final:   ${saldoFinal}`);
  console.log(`Esperado:      0`);
  console.log(`Reintentos 409: ${reintentos409.name}`);
  console.log(`=================\n`);

  if (saldoFinal === 0) {
    saldoFinalCorrecto.add(1);
  }

  check(res, {
    'saldo_final_exactamente_cero': () => saldoFinal === 0,
  });
}

export function handleSummary(data) {
  return {
    'load-tests/last-run-summary.json': JSON.stringify(data, null, 2),
    stdout: textSummary(data),
  };
}

function textSummary(data) {
  const ok = data.metrics['retiros_ok'] ? data.metrics['retiros_ok'].values.count : '?';
  const r409 = data.metrics['reintentos_409'] ? data.metrics['reintentos_409'].values.count : 0;
  const pass = data.metrics['saldo_final_correcto'] ? data.metrics['saldo_final_correcto'].values.count : 0;
  return `\n[SUMMARY] retiros_ok=${ok} reintentos_409=${r409} saldo_final_correcto=${pass}\n`;
}
