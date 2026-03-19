export interface CartItem {
  id: number;
  productId: number;
  productName: string;
  productImage: string;
  sku: string;
  price: number;
  quantity: number;
  selected: boolean;
}

export interface CheckoutAddress {
  receiverName: string;
  phone: string;
  detail: string;
}
