import { Link, NavLink, Outlet } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useCartStore } from '@/store/cartStore';
import { useAuthStore } from '@/store/authStore';

const navClassName = ({ isActive }: { isActive: boolean }) =>
  isActive ? 'shell-nav-link shell-nav-link--active' : 'shell-nav-link';

export function Shell() {
  const { t } = useTranslation();
  const itemCount = useCartStore((state) => state.items.length);
  const user = useAuthStore((state) => state.user);

  return (
    <div className="app-shell">
      <header className="shell-header">
        <div className="container shell-header__inner">
          <Link className="shell-brand" to="/">
            <span className="shell-brand__mark">WD</span>
            <span>
              <strong>White Atelier</strong>
              <small>Wedding Dress House</small>
            </span>
          </Link>

          <nav className="shell-nav">
            <NavLink className={navClassName} to="/">
              {t('nav.home')}
            </NavLink>
            <NavLink className={navClassName} to="/products">
              {t('nav.products')}
            </NavLink>
            <NavLink className={navClassName} to="/cart">
              {t('nav.cart')}
            </NavLink>
            <NavLink className={navClassName} to="/checkout">
              {t('nav.checkout')}
            </NavLink>
            <NavLink className={navClassName} to="/login">
              {user ? user.nickname : t('nav.login')}
            </NavLink>
          </nav>

          <Link className="shell-cart-badge" to="/cart">
            Cart
            <span>{itemCount}</span>
          </Link>
        </div>
      </header>

      <main className="app-main">
        <Outlet />
      </main>

      <footer className="shell-footer">
        <div className="container shell-footer__inner">
          <div>
            <p className="eyebrow">Private fitting</p>
            <h3>White Atelier</h3>
            <p className="muted">
              A luxury bridal storefront MVP with product discovery, cart, checkout,
              and mock service integration.
            </p>
          </div>
          <div className="shell-footer__links">
            <Link to="/products">Collections</Link>
            <Link to="/checkout">Checkout</Link>
            <Link to="/login">Account</Link>
          </div>
        </div>
      </footer>
    </div>
  );
}
