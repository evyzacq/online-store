import { describe, expect, it } from 'vitest';
import { getProducts, getRecommendedProducts } from '@/api/product';

describe('product api mock', () => {
  it('filters by keyword and category', async () => {
    const result = await getProducts({ keyword: 'lace', categoryId: 2 });

    expect(result.total).toBe(1);
    expect(result.list[0].name).toBe('Roseline Lace');
  });

  it('returns the curated recommendation set', async () => {
    const recommended = await getRecommendedProducts();

    expect(recommended.length).toBeGreaterThanOrEqual(3);
    expect(recommended.every((product) => product.recommended)).toBe(true);
  });
});
