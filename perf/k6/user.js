import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URLS, COMMON_HEADERS, sleepBetween } from './lib/config.js';

export const options = {
  vus: 10,
  duration: '30s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<300', 'p(99)<500'],
  },
};

export default function () {
  const suffix = `${__VU}-${__ITER}`;
  const registerPayload = JSON.stringify({
    username: `perf-user-${suffix}`,
    password: 'secret123',
    phone: '',
    email: ''
  });

  const registerResponse = http.post(
    `${BASE_URLS.user}/api/v1/auth/register`,
    registerPayload,
    { headers: COMMON_HEADERS },
  );

  check(registerResponse, {
    'register 200': (r) => r.status === 200,
  });

  const loginResponse = http.post(
    `${BASE_URLS.user}/api/v1/auth/login`,
    JSON.stringify({
      account: `perf-user-${suffix}`,
      password: 'secret123',
    }),
    { headers: COMMON_HEADERS },
  );

  check(loginResponse, {
    'login 200': (r) => r.status === 200,
    'login contains token': (r) => r.body && r.body.includes('accessToken'),
  });

  sleep(sleepBetween());
}
