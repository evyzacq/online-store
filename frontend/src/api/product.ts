import type { PaginatedResponse } from '@/types/api';
import type { Category, Product, ProductFilter } from '@/types/product';
import { delay, mockCategories, mockProducts } from './mockData';
import { apiClient, unwrap } from './client';

export const getCategories = async (): Promise<Category[]> => {
  try {
    const response = await apiClient.get('/v1/categories');
    return unwrap<Category[]>(response).map((category) => ({
      id: category.id,
      name: category.name,
      description: category.description ?? 'Curated bridal style.',
    }));
  } catch {
    return delay(mockCategories);
  }
};

export const getProducts = async (
  filter: ProductFilter = {},
  page = 1,
  pageSize = 12,
): Promise<PaginatedResponse<Product>> => {
  try {
    const response = await apiClient.get('/v1/products', {
      params: {
        page,
        pageSize,
        categoryId: filter.categoryId,
        keyword: filter.keyword,
      },
    });

    const data = unwrap<PaginatedResponse<Product>>(response);
    return {
      ...data,
      list: data.list.map((product) => ({
        ...product,
        rating: product.rating ?? 4.8,
        tags: product.tags ?? [],
        sizes: product.sizes ?? ['S', 'M', 'L'],
        colors: product.colors ?? ['Ivory'],
        images: product.images ?? [product.mainImage],
        story: product.story ?? product.subtitle,
        description: product.description ?? product.subtitle,
        recommended: product.recommended ?? false,
      })),
    };
  } catch {
  const keyword = filter.keyword?.trim().toLowerCase();
  const list = mockProducts.filter((product) => {
    const matchesKeyword =
      !keyword ||
      [product.name, product.subtitle, product.categoryName, ...product.tags]
        .join(' ')
        .toLowerCase()
        .includes(keyword);
    const matchesCategory = !filter.categoryId || product.categoryId === filter.categoryId;
    const matchesMin = filter.minPrice ? product.price >= filter.minPrice : true;
    const matchesMax = filter.maxPrice ? product.price <= filter.maxPrice : true;
    return matchesKeyword && matchesCategory && matchesMin && matchesMax;
  });

  const start = (page - 1) * pageSize;
  return delay({
    list: list.slice(start, start + pageSize),
    total: list.length,
    page,
    pageSize,
  });
  }
};

export const getProductById = async (id: number): Promise<Product | undefined> => {
  try {
    const response = await apiClient.get(`/v1/products/${id}`);
    const data = unwrap<Product>(response);
    return {
      ...data,
      rating: data.rating ?? 4.9,
      tags: data.tags ?? [],
      sizes: data.sizes ?? ['S', 'M', 'L'],
      colors: data.colors ?? ['Ivory'],
      images: data.images ?? [data.mainImage],
      story: data.story ?? data.subtitle,
      description: data.description ?? data.subtitle,
      recommended: data.recommended ?? true,
    };
  } catch {
    return delay(mockProducts.find((product) => product.id === id));
  }
};

export const getRecommendedProducts = async (): Promise<Product[]> => {
  try {
    const response = await apiClient.post('/v1/products/recommend', {});
    const data = unwrap<Product[]>(response);
    return data.map((product) => ({
      ...product,
      rating: product.rating ?? 4.9,
      tags: product.tags ?? [],
      sizes: product.sizes ?? ['S', 'M', 'L'],
      colors: product.colors ?? ['Ivory'],
      images: product.images ?? [product.mainImage],
      story: product.story ?? product.subtitle,
      description: product.description ?? product.subtitle,
      recommended: true,
    }));
  } catch {
    return delay(mockProducts.filter((product) => product.recommended));
  }
};
