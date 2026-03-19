import { useMemo, useState } from 'react';
import { createOrder } from '@/api/order';
import { mockAddresses } from '@/api/mockData';
import { createPayment } from '@/api/payment';
import { selectCartSummary, useCartStore } from '@/store/cartStore';
import type { PaymentMethod } from '@/types/order';

export default function Checkout() {
  const items = useCartStore((state) => state.items);
  const clearCart = useCartStore((state) => state.clearCart);
  const summary = useMemo(() => selectCartSummary(items), [items]);
  const [addressId, setAddressId] = useState(mockAddresses[0]?.id ?? 0);
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>('wechat');
  const [result, setResult] = useState<{ orderNo: string; paymentUrl: string } | null>(null);

  const handlePlaceOrder = async () => {
    const order = await createOrder({
      items,
      addressId,
      paymentMethod,
    });
    const payment = await createPayment(order, paymentMethod);
    setResult({ orderNo: order.orderNo, paymentUrl: payment.paymentUrl });
    clearCart();
  };

  return (
    <div className="page">
      <div className="container checkout-layout">
        <section className="glass-card checkout-form">
          <p className="eyebrow">Checkout</p>
          <h1 className="section-title section-title--sm">Complete your bridal order</h1>

          <div className="checkout-block">
            <h3>Address</h3>
            {mockAddresses.map((address) => (
              <label className="radio-card" key={address.id}>
                <input
                  checked={addressId === address.id}
                  name="address"
                  onChange={() => setAddressId(address.id)}
                  type="radio"
                />
                <span>
                  <strong>{address.receiverName}</strong>
                  <small>
                    {address.province}, {address.city}, {address.district}, {address.detailAddress}
                  </small>
                </span>
              </label>
            ))}
          </div>

          <div className="checkout-block">
            <h3>Payment</h3>
            {(['wechat', 'alipay', 'card'] as PaymentMethod[]).map((method) => (
              <label className="radio-card" key={method}>
                <input
                  checked={paymentMethod === method}
                  name="payment"
                  onChange={() => setPaymentMethod(method)}
                  type="radio"
                />
                <span>
                  <strong>{method}</strong>
                </span>
              </label>
            ))}
          </div>

          <button className="btn-primary" onClick={handlePlaceOrder} type="button">
            Place order
          </button>

          {result && (
            <div className="checkout-result">
              <strong>Order created: {result.orderNo}</strong>
              <p className="muted">Mock payment URL: {result.paymentUrl}</p>
            </div>
          )}
        </section>

        <aside className="glass-card cart-summary">
          <p className="eyebrow">Order recap</p>
          <div className="summary-row">
            <span>Items</span>
            <strong>{summary.itemCount}</strong>
          </div>
          <div className="summary-row">
            <span>Subtotal</span>
            <strong>¥{summary.subtotal.toLocaleString('zh-CN')}</strong>
          </div>
          <div className="summary-row">
            <span>Shipping</span>
            <strong>¥{summary.shippingFee.toLocaleString('zh-CN')}</strong>
          </div>
          <div className="summary-row">
            <span>Discount</span>
            <strong>-¥{summary.discount.toLocaleString('zh-CN')}</strong>
          </div>
        </aside>
      </div>
    </div>
  );
}
