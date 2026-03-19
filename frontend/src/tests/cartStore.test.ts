import { beforeEach, describe, expect, it } from 'vitest';
import { mockCart } from '@/api/mockData';
import { selectCartSummary, useCartStore } from '@/store/cartStore';

describe('cart store', () => {
  beforeEach(() => {
    localStorage.clear();
    useCartStore.setState({ items: mockCart });
  });

  it('merges quantities for the same product', () => {
    const initialCount = useCartStore.getState().items[0]?.quantity ?? 0;

    useCartStore.getState().addItem({
      id: 999,
      productId: mockCart[0].productId,
      productName: mockCart[0].productName,
      productImage: mockCart[0].productImage,
      sku: mockCart[0].sku,
      price: mockCart[0].price,
      quantity: 2,
      selected: true,
    });

    expect(useCartStore.getState().items[0].quantity).toBe(initialCount + 2);
  });

  it('calculates the expected summary for selected items', () => {
    const summary = selectCartSummary(useCartStore.getState().items);

    expect(summary.itemCount).toBe(2);
    expect(summary.subtotal).toBe(38600);
    expect(summary.shippingFee).toBe(0);
    expect(summary.discount).toBe(800);
  });
});
