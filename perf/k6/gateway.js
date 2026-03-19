import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URLS, sleepBetween } from './lib/config.js';

export const options = {
  vus: 20,
  duration: '30s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<250', 'p(99)<500'],
  },
};

export default function () {
  const response = http.get(`${BASE_URLS.gateway}/api/v1/products`);
  check(response, {
    'gateway products 200': (r) => r.status === 200,
    'gateway response wrapped': (r) => r.body && r.body.includes('"code"'),
  });
  sleep(sleepBetween());
}
