import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URLS, COMMON_HEADERS, sleepBetween } from './lib/config.js';

export const options = {
  vus: 10,
  duration: '30s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<300', 'p(99)<550'],
  },
};

export default function () {
  const createResponse = http.post(
    `${BASE_URLS.payment}/api/v1/payments/create`,
    JSON.stringify({
      orderNo: `WD-PERF-${__VU}-${__ITER}`,
      userId: 1001,
      amount: 16800,
      payType: 'wechat',
    }),
    { headers: COMMON_HEADERS },
  );

  check(createResponse, {
    'payment create 200': (r) => r.status === 200,
  });

  let paymentNo = '';
  try {
    paymentNo = JSON.parse(createResponse.body).data.paymentNo;
  } catch (error) {
    paymentNo = '';
  }

  if (paymentNo) {
    const queryResponse = http.get(`${BASE_URLS.payment}/api/v1/payments/${paymentNo}`);
    check(queryResponse, {
      'payment query 200': (r) => r.status === 200,
    });

    const callbackResponse = http.post(
      `${BASE_URLS.payment}/api/v1/payments/callback`,
      JSON.stringify({
        paymentNo,
        orderNo: `WD-PERF-${__VU}-${__ITER}`,
        transactionId: `TX-${__VU}-${__ITER}`,
        status: 'SUCCESS',
        amount: 16800,
      }),
      { headers: COMMON_HEADERS },
    );
    check(callbackResponse, {
      'payment callback 200': (r) => r.status === 200,
    });

    const refundResponse = http.post(
      `${BASE_URLS.payment}/api/v1/payments/refund`,
      JSON.stringify({
        paymentNo,
        orderNo: `WD-PERF-${__VU}-${__ITER}`,
        amount: 16800,
        reason: 'perf baseline',
      }),
      { headers: COMMON_HEADERS },
    );
    check(refundResponse, {
      'payment refund 200': (r) => r.status === 200,
    });
  }

  sleep(sleepBetween());
}
