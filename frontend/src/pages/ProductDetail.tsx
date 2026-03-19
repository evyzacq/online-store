import { useEffect, useMemo, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getProductById } from '@/api/product';
import { useCartStore } from '@/store/cartStore';
import type { Product } from '@/types/product';

export default function ProductDetail() {
  const { id } = useParams();
  const [product, setProduct] = useState<Product | undefined>();
  const [quantity, setQuantity] = useState(1);
  const addItem = useCartStore((state) => state.addItem);

  useEffect(() => {
    if (id) {
      getProductById(Number(id)).then(setProduct);
    }
  }, [id]);

  const priceLabel = useMemo(
    () => (product ? `¥${product.price.toLocaleString('zh-CN')}` : ''),
    [product],
  );

  if (!product) {
    return (
      <div className="page">
        <div className="container">
          <div className="glass-card empty-state">
            <h2>Dress not found</h2>
            <Link className="btn-primary" to="/products">
              Back to collection
            </Link>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="page">
      <div className="container">
        <section className="detail-layout glass-card">
          <div className="detail-gallery">
            <img alt={product.name} className="detail-gallery__hero" src={product.mainImage} />
            <div className="detail-gallery__thumbs">
              {product.images.map((image, index) => (
                <img alt={`${product.name} ${index + 1}`} key={image} src={image} />
              ))}
            </div>
          </div>

          <div className="detail-panel">
            <p className="eyebrow">{product.categoryName}</p>
            <h1 className="section-title section-title--sm">{product.name}</h1>
            <p className="detail-price">{priceLabel}</p>
            <p className="section-subtitle">{product.subtitle}</p>
            <p className="muted">{product.story}</p>

            <div className="detail-meta">
              <span>Sizes: {product.sizes.join(', ')}</span>
              <span>Colors: {product.colors.join(', ')}</span>
              <span>Stock: {product.stock}</span>
            </div>

            <div className="detail-actions">
              <label className="detail-qty">
                Qty
                <input
                  className="field"
                  min={1}
                  onChange={(event) => setQuantity(Number(event.target.value))}
                  type="number"
                  value={quantity}
                />
              </label>
              <button
                className="btn-primary"
                onClick={() =>
                  addItem({
                    id: Date.now(),
                    productId: product.id,
                    productName: product.name,
                    productImage: product.mainImage,
                    sku: `${product.colors[0]} / ${product.sizes[1] ?? product.sizes[0]}`,
                    price: product.price,
                    quantity,
                    selected: true,
                  })
                }
                type="button"
              >
                Add to cart
              </button>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}
