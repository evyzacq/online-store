import { Link } from 'react-router-dom';
import type { Product } from '@/types/product';

interface ProductCardProps {
  product: Product;
}

export function ProductCard({ product }: ProductCardProps) {
  return (
    <article className="product-card glass-card">
      <Link className="product-card__image-link" to={`/products/${product.id}`}>
        <img alt={product.name} className="product-card__image" src={product.mainImage} />
      </Link>
      <div className="product-card__body">
        <p className="product-card__category">{product.categoryName}</p>
        <Link className="product-card__title" to={`/products/${product.id}`}>
          {product.name}
        </Link>
        <p className="product-card__subtitle">{product.subtitle}</p>
        <div className="product-card__meta">
          <strong>¥{product.price.toLocaleString('zh-CN')}</strong>
          <span>{product.sales} sold</span>
        </div>
      </div>
    </article>
  );
}
