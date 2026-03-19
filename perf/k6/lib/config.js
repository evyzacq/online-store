export const BASE_URLS = {
  frontend: __ENV.FRONTEND_BASE_URL || 'http://localhost:8088',
  gateway: __ENV.GATEWAY_BASE_URL || 'http://localhost:8080',
  user: __ENV.USER_BASE_URL || 'http://localhost:8081',
  product: __ENV.PRODUCT_BASE_URL || 'http://localhost:8082',
  order: __ENV.ORDER_BASE_URL || 'http://localhost:8083',
  payment: __ENV.PAYMENT_BASE_URL || 'http://localhost:8084',
};

export const COMMON_HEADERS = {
  'Content-Type': 'application/json',
};

export function sleepBetween() {
  return Math.random() * 0.8 + 0.2;
}
