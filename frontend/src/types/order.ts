import type { CartItem } from './cart';

export type PaymentMethod = 'wechat' | 'alipay' | 'card';

export interface CreateOrderRequest {
  items: CartItem[];
  addressId: number;
  paymentMethod: PaymentMethod;
  note?: string;
}

export interface OrderSummary {
  orderNo: string;
  amount: number;
  paymentMethod: PaymentMethod;
  itemCount: number;
}
