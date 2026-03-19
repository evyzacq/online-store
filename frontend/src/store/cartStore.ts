import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';

import type { CartItem } from '@/types/cart';
import { mockCart } from '@/api/mockData';

interface CartState {
  items: CartItem[];
  addItem: (item: CartItem) => void;
  updateQuantity: (id: number, quantity: number) => void;
  removeItem: (id: number) => void;
  toggleSelected: (id: number, selected?: boolean) => void;
  selectAll: (selected: boolean) => void;
  clearCart: () => void;
  resetDemoCart: () => void;
}

const updateItem = (items: CartItem[], id: number, updater: (item: CartItem) => CartItem) =>
  items.map((item) => (item.id === id ? updater(item) : item));

export const useCartStore = create<CartState>()(
  persist(
    (set) => ({
      items: mockCart,
      addItem: (item) =>
        set((state) => {
          const existing = state.items.find((entry) => entry.productId === item.productId);
          if (existing) {
            return {
              items: updateItem(state.items, existing.id, (entry) => ({
                ...entry,
                quantity: entry.quantity + item.quantity,
              })),
            };
          }
          return { items: [item, ...state.items] };
        }),
      updateQuantity: (id, quantity) =>
        set((state) => ({
          items: updateItem(state.items, id, (item) => ({ ...item, quantity: Math.max(1, quantity) })),
        })),
      removeItem: (id) => set((state) => ({ items: state.items.filter((item) => item.id !== id) })),
      toggleSelected: (id, selected) =>
        set((state) => ({
          items: updateItem(state.items, id, (item) => ({
            ...item,
            selected: selected ?? !item.selected,
          })),
        })),
      selectAll: (selected) =>
        set((state) => ({ items: state.items.map((item) => ({ ...item, selected })) })),
      clearCart: () => set({ items: [] }),
      resetDemoCart: () => set({ items: mockCart }),
    }),
    {
      name: 'wedding-cart',
      storage: createJSONStorage(() => localStorage),
    },
  ),
);

export const selectCartSummary = (items: CartItem[]) => {
  const selectedItems = items.filter((item) => item.selected);
  const subtotal = selectedItems.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const itemCount = selectedItems.reduce((sum, item) => sum + item.quantity, 0);

  return {
    selectedItems,
    subtotal,
    itemCount,
    shippingFee: subtotal > 15000 ? 0 : 88,
    discount: subtotal > 30000 ? 800 : 0,
  };
};
