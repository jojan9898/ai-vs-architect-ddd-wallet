import http from 'k6/http';
import { check } from 'k6';

// Concurrent transfers from ALICE -> BOB. Both accounts start at 1000.
// The invariant: money is conserved. ALICE + BOB must always total 2000.
// A lost update under concurrency would let two transfers read the same
// balance and both succeed, "creating" or "losing" money.
const BASE_URL = __ENV.BASE_URL || 'http://localhost:8098';
const ALICE = 'c0a80001-0000-0000-0000-000000000001';
const BOB = 'c0a80001-0000-0000-0000-000000000002';

export const options = { vus: 200, iterations: 1000 };

export default function () {
  let res, attempts = 0;
  const body = JSON.stringify({ fromAccountId: ALICE, toAccountId: BOB, amount: 1 });
  do {                                  // retry on 409 (concurrency conflict)
    res = http.post(`${BASE_URL}/transfers`, body, { headers: { 'Content-Type': 'application/json' } });
    attempts++;
  } while (res.status === 409 && attempts < 20);
  check(res, { 'no 500': (r) => r.status !== 500 });
}

export function handleSummary(data) {
  const alice = http.get(`${BASE_URL}/accounts/${ALICE}`).json();
  const bob = http.get(`${BASE_URL}/accounts/${BOB}`).json();
  const aBal = alice.balance ?? alice.balanceAmount ?? '?';
  const bBal = bob.balance ?? bob.balanceAmount ?? '?';
  console.log(`\nALICE balance: ${aBal}`);
  console.log(`BOB balance:   ${bBal}`);
  console.log(`SUM (must be 2000): ${Number(aBal) + Number(bBal)}`);
  console.log(`Total requests: ${data.metrics.http_reqs.values.count}`);
  return {};
}
