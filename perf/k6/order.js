import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URLS, COMMON_HEADERS, sleepBetween } from './lib/config.js';

export const options = {
  vus: 10,
  duration: '30s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<350', 'p(99)<650'],
  },
};

export default function () {
  const cartResponse = http.post(
    `${BASE_URLS.order}/api/v1/cart/items`,
    JSON.stringify({
      userId: 1001,
      productId: 1001,
      skuId: 10011,
      productName: 'Aurora Silk',
      productImage: 'hero.jpg',
      skuDescription: 'Ivory / M',
      quantity: 1,
      price: 16800,
    }),
    { headers: COMMON_HEADERS },
  );

  check(cartResponse, {
    'cart add 200': (r) => r.status === 200,
  });

  const createOrderResponse = http.post(
    `${BASE_URLS.order}/api/v1/orders`,
    JSON.stringify({
      userId: 1001,
      addressId: 1,
      paymentMethod: 'wechat',
      note: 'perf baseline',
      items: [
        {
          productId: 1001,
          skuId: 10011,
          productName: 'Aurora Silk',
          productImage: 'hero.jpg',
          skuDescription: 'Ivory / M',
          quantity: 1,
          price: 16800,
        },
      ],
    }),
    { headers: COMMON_HEADERS },
  );

  check(createOrderResponse, {
    'order create 200': (r) => r.status === 200,
  });

  const listOrderResponse = http.get(`${BASE_URLS.order}/api/v1/orders?userId=1001`);
  check(listOrderResponse, {
    'order list 200': (r) => r.status === 200,
  });

  sleep(sleepBetween());
}
