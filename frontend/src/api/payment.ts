import type { OrderSummary, PaymentMethod } from '@/types/order';
import { delay } from './mockData';
import { apiClient, unwrap } from './client';

export interface PaymentPreview {
  paymentUrl: string;
  qrCodeLabel: string;
}

export const createPayment = async (
  order: OrderSummary,
  method: PaymentMethod,
): Promise<PaymentPreview> => {
  try {
    const response = await apiClient.post('/v1/payments/create', {
      orderNo: order.orderNo,
      userId: 1001,
      amount: order.amount,
      payType: method,
    });
    const data = unwrap<{ payUrl: string; paymentNo: string }>(response);
    return {
      paymentUrl: data.payUrl,
      qrCodeLabel: data.paymentNo,
    };
  } catch {
    return delay({
      paymentUrl: `/mock/pay/${method}/${order.orderNo}`,
      qrCodeLabel: `SCAN-${method.toUpperCase()}-${order.orderNo}`,
    });
  }
};
