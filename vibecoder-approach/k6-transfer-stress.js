import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const FROM = __ENV.FROM_ID || 'c0a80001-0000-0000-0000-000000000001';
const TO   = __ENV.TO_ID   || 'c0a80001-0000-0000-0000-000000000002';
const AMOUNT = __ENV.AMOUNT || '1.00';

export const options = {
    vus: 100,
    iterations: 100,
};

export default function () {
    let res;
    let attempts = 0;
    const payload = JSON.stringify({
        fromAccountId: FROM,
        toAccountId: TO,
        amount: parseFloat(AMOUNT),
    });
    const params = { headers: { 'Content-Type': 'application/json' } };

    do {
        res = http.post(`${BASE_URL}/transfers`, payload, params);
        if (res.status === 409) {
            sleep(0.01);
        }
    } while (res.status === 409 && ++attempts < 10);

    check(res, {
        'status is 200 or 400 (not 500)': (r) => r.status === 200 || r.status === 400,
        'no server error': (r) => r.status !== 500,
    });
}
