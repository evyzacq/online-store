import type { CartItem } from '@/types/cart';
import type { CreateOrderRequest, OrderSummary } from '@/types/order';
import { delay } from './mockData';
import { apiClient, unwrap } from './client';

export const createOrder = async (payload: CreateOrderRequest): Promise<OrderSummary> => {
  try {
    const response = await apiClient.post('/v1/orders', {
      userId: 1001,
      addressId: payload.addressId,
      paymentMethod: payload.paymentMethod,
      note: payload.note,
      items: payload.items
        .filter((item) => item.selected)
        .map((item) => ({
          productId: item.productId,
          skuId: item.id,
          productName: item.productName,
          productImage: item.productImage,
          skuDescription: item.sku,
          quantity: item.quantity,
          price: item.price,
        })),
    });
    const data = unwrap<{
      orderNo: string;
      payAmount: number;
      paymentMethod: string;
      items: Array<{ quantity: number }>;
    }>(response);
    return {
      orderNo: data.orderNo,
      amount: data.payAmount,
      paymentMethod: (data.paymentMethod as OrderSummary['paymentMethod']) ?? payload.paymentMethod,
      itemCount: data.items?.reduce((sum, item) => sum + item.quantity, 0) ?? payload.items.length,
    };
  } catch {
  const amount = payload.items
    .filter((item) => item.selected)
    .reduce((sum, item) => sum + item.price * item.quantity, 0);

  return delay({
    orderNo: `WD${Date.now()}`,
    amount,
    paymentMethod: payload.paymentMethod,
    itemCount: payload.items.reduce((sum, item) => sum + item.quantity, 0),
  });
  }
};

export const getCartPreview = async (items: CartItem[]): Promise<CartItem[]> => delay(items);
