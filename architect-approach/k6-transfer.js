import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE = __ENV.BASE_URL || 'http://localhost:8090';
const ALICE = 'c0a80001-0000-0000-0000-000000000001';
const BOB = 'c0a80001-0000-0000-0000-000000000002';

export const options = {
    vus: 200,
    iterations: 200,
    thresholds: {
        http_req_failed: ['rate===0.00'],
        http_5xx: ['rate===0.00'],
    },
};

export default function () {
    const payload = JSON.stringify({
        fromAccountId: ALICE,
        toAccountId: BOB,
        amount: 1.00,
    });

    const params = { headers: { 'Content-Type': 'application/json' } };

    let res;
    let attempts = 0;
    do {
        res = http.post(`${BASE}/transfers`, payload, params);
        if (res.status === 409) {
            sleep(0.005);
        }
    } while (res.status === 409 && ++attempts < 20);

    check(res, {
        'status is 200 or 409 (never 500)': (r) => r.status === 200 || r.status === 409,
        'no server error': (r) => r.status < 500,
    });
}

export function handleSummary() {
    return {};
}
