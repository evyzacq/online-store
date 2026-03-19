import { Link } from 'react-router-dom';
import { selectCartSummary, useCartStore } from '@/store/cartStore';

export default function Cart() {
  const { items, updateQuantity, removeItem, toggleSelected, selectAll } = useCartStore();
  const summary = selectCartSummary(items);

  return (
    <div className="page">
      <div className="container cart-layout">
        <section className="glass-card cart-list">
          <div className="cart-list__head">
            <h1 className="section-title section-title--sm">Shopping bag</h1>
            <button className="btn-secondary" onClick={() => selectAll(true)} type="button">
              Select all
            </button>
          </div>

          {items.map((item) => (
            <article className="cart-row" key={item.id}>
              <input
                checked={item.selected}
                onChange={() => toggleSelected(item.id)}
                type="checkbox"
              />
              <img alt={item.productName} className="cart-row__image" src={item.productImage} />
              <div className="cart-row__body">
                <strong>{item.productName}</strong>
                <p className="muted">{item.sku}</p>
              </div>
              <div className="cart-row__controls">
                <span>¥{item.price.toLocaleString('zh-CN')}</span>
                <input
                  className="field"
                  min={1}
                  onChange={(event) => updateQuantity(item.id, Number(event.target.value))}
                  type="number"
                  value={item.quantity}
                />
                <button className="text-link text-link--danger" onClick={() => removeItem(item.id)} type="button">
                  Remove
                </button>
              </div>
            </article>
          ))}
        </section>

        <aside className="glass-card cart-summary">
          <p className="eyebrow">Summary</p>
          <h2>{summary.itemCount} items selected</h2>
          <div className="summary-row">
            <span>Subtotal</span>
            <strong>¥{summary.subtotal.toLocaleString('zh-CN')}</strong>
          </div>
          <div className="summary-row">
            <span>Shipping</span>
            <strong>¥{summary.shippingFee.toLocaleString('zh-CN')}</strong>
          </div>
          <div className="summary-row">
            <span>Discount</span>
            <strong>-¥{summary.discount.toLocaleString('zh-CN')}</strong>
          </div>
          <div className="summary-row summary-row--total">
            <span>Total</span>
            <strong>
              ¥{(summary.subtotal + summary.shippingFee - summary.discount).toLocaleString('zh-CN')}
            </strong>
          </div>
          <Link className="btn-primary" to="/checkout">
            Continue to checkout
          </Link>
        </aside>
      </div>
    </div>
  );
}
