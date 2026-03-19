import { useEffect, useState } from 'react';
import { getCategories, getProducts } from '@/api/product';
import { ProductCard } from '@/components/product/ProductCard';
import type { Category, Product } from '@/types/product';

export default function ProductList() {
  const [categories, setCategories] = useState<Category[]>([]);
  const [products, setProducts] = useState<Product[]>([]);
  const [keyword, setKeyword] = useState('');
  const [categoryId, setCategoryId] = useState<number | undefined>();

  useEffect(() => {
    getCategories().then(setCategories);
  }, []);

  useEffect(() => {
    getProducts({ keyword, categoryId }).then((result) => setProducts(result.list));
  }, [keyword, categoryId]);

  return (
    <div className="page">
      <div className="container">
        <section className="glass-card filter-bar">
          <div>
            <p className="eyebrow">Collection</p>
            <h1 className="section-title section-title--sm">Browse the bridal catalogue</h1>
          </div>
          <div className="filter-bar__controls">
            <input
              className="field"
              onChange={(event) => setKeyword(event.target.value)}
              placeholder="Search by style or mood"
              value={keyword}
            />
            <select
              className="field"
              onChange={(event) =>
                setCategoryId(event.target.value ? Number(event.target.value) : undefined)
              }
              value={categoryId ?? ''}
            >
              <option value="">All collections</option>
              {categories.map((category) => (
                <option key={category.id} value={category.id}>
                  {category.name}
                </option>
              ))}
            </select>
          </div>
        </section>

        <section className="section-block">
          <div className="product-grid">
            {products.map((product) => (
              <ProductCard key={product.id} product={product} />
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}
