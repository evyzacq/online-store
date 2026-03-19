import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URLS, COMMON_HEADERS, sleepBetween } from './lib/config.js';

export const options = {
  vus: 20,
  duration: '30s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<250', 'p(99)<450'],
  },
};

export default function () {
  const listResponse = http.get(`${BASE_URLS.product}/api/v1/products`);
  check(listResponse, {
    'product list 200': (r) => r.status === 200,
  });

  const detailResponse = http.get(`${BASE_URLS.product}/api/v1/products/1001`);
  check(detailResponse, {
    'product detail 200': (r) => r.status === 200,
  });

  const recommendResponse = http.post(
    `${BASE_URLS.product}/api/v1/products/recommend`,
    JSON.stringify({ size: 4 }),
    { headers: COMMON_HEADERS },
  );
  check(recommendResponse, {
    'product recommend 200': (r) => r.status === 200,
  });

  sleep(sleepBetween());
}
