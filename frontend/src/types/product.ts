export interface Category {
  id: number;
  name: string;
  description: string;
}

export interface Product {
  id: number;
  name: string;
  subtitle: string;
  categoryId: number;
  categoryName: string;
  price: number;
  originalPrice: number;
  rating: number;
  sales: number;
  mainImage: string;
  images: string[];
  sizes: string[];
  colors: string[];
  stock: number;
  story: string;
  description: string;
  tags: string[];
  recommended: boolean;
}

export interface ProductFilter {
  keyword?: string;
  categoryId?: number;
  minPrice?: number;
  maxPrice?: number;
}
