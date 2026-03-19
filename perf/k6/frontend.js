import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URLS, sleepBetween } from './lib/config.js';

export const options = {
  vus: 10,
  duration: '30s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<800', 'p(99)<1200'],
  },
};

export default function () {
  const response = http.get(`${BASE_URLS.frontend}/`);
  check(response, {
    'frontend home 200': (r) => r.status === 200,
    'frontend has html': (r) => r.body && r.body.includes('<!doctype html>'),
  });
  sleep(sleepBetween());
}
