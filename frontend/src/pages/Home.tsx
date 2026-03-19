import { Link } from 'react-router-dom';
import { mockCategories } from '@/api/mockData';
import { getRecommendedProducts } from '@/api/product';
import { ProductCard } from '@/components/product/ProductCard';
import type { Product } from '@/types/product';
import { useEffect, useState } from 'react';

export default function Home() {
  const [products, setProducts] = useState<Product[]>([]);

  useEffect(() => {
    getRecommendedProducts().then(setProducts);
  }, []);

  return (
    <div className="page">
      <div className="container">
        <section className="hero-card glass-card hero-layout">
          <div>
            <p className="eyebrow">Luxury bridal experience</p>
            <h1 className="section-title">Find the dress that feels like your moment.</h1>
            <p className="section-subtitle">
              Built from your planning docs, this MVP focuses on elegant discovery,
              thoughtful styling, and a smooth path from browsing to checkout.
            </p>
            <div className="hero-actions">
              <Link className="btn-primary" to="/products">
                Explore collection
              </Link>
              <Link className="btn-secondary" to="/checkout">
                Book your order flow
              </Link>
            </div>
          </div>
          <div className="hero-panel">
            <div className="hero-panel__badge">AI-ready architecture</div>
            <ul className="hero-panel__list">
              <li>Global storefront structure</li>
              <li>Microservice-aligned APIs</li>
              <li>Mock purchase flow</li>
            </ul>
          </div>
        </section>

        <section className="section-block">
          <div className="section-heading">
            <div>
              <p className="eyebrow">Style focus</p>
              <h2 className="section-title section-title--sm">Collections with distinct moods</h2>
            </div>
          </div>
          <div className="category-grid">
            {mockCategories.map((category) => (
              <article className="category-card glass-card" key={category.id}>
                <h3>{category.name}</h3>
                <p className="muted">{category.description}</p>
              </article>
            ))}
          </div>
        </section>

        <section className="section-block">
          <div className="section-heading">
            <div>
              <p className="eyebrow">Recommended</p>
              <h2 className="section-title section-title--sm">A curated first look</h2>
            </div>
            <Link className="text-link" to="/products">
              View all dresses
            </Link>
          </div>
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
