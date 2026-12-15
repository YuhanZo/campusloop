import { Link, useNavigate } from 'react-router-dom';
import QuantityStepper from '../components/catalog/QuantityStepper';
import { MoonIcon } from '../components/layout/Ornaments';
import { useCatalog } from '../context/CatalogContext';
import { useCheckout } from '../context/CheckoutContext';
import { PATHS, itemPath } from '../routes';
import { cartProblems, hasProblems, maxQuantity, summarizeCart } from '../utils/cart';
import { formatMoney } from '../utils/money';

/** Review the bag: change quantities (1 to available stock), remove lines, see the subtotal. */
export default function CartPage() {
  const { itemsById, status } = useCatalog();
  const { cart, setQuantity, remove } = useCheckout();
  const navigate = useNavigate();
  const summary = summarizeCart(cart, itemsById);
  const blocked = hasProblems(cartProblems(cart, itemsById)) || summary.lines.length === 0;

  if (cart.length === 0) {
    return (
      <div className="container page-head">
        <h1>Your bag</h1>
        <div className="empty-state">
          <h2>Your bag is empty</h2>
          <p className="muted">Find something good on the loop.</p>
          <Link to={PATHS.shop} className="btn btn-primary">Browse listings</Link>
        </div>
      </div>
    );
  }
  if (status === 'loading' && summary.lines.length === 0) return <p className="container page-head muted">Loading your bag…</p>;

  return (
    <div className="container">
      <div className="page-head">
        <h1>Your bag</h1>
      </div>
      <div className="cart-layout">
        <div>
          {summary.missing.length > 0 && (
            <div className="alert alert-warning" role="alert">
              <p>Some items are no longer listed.</p>
              {summary.missing.map((id) => (
                <button key={id} type="button" className="btn btn-ghost" onClick={() => remove(id)}>Remove {id}</button>
              ))}
            </div>
          )}
          <ul className="cart-lines">
            {summary.lines.map(({ item, quantity, lineTotal }) => {
              const max = maxQuantity(item);
              return (
                <li key={item.id} className="cart-line">
                  {item.imageUrl ? <img src={item.imageUrl} alt="" width={88} height={88} /> : <span />}
                  <div>
                    <div className="line-top">
                      <Link to={itemPath(item.id)}>{item.name}</Link>
                      <span className="num">{formatMoney(lineTotal)}</span>
                    </div>
                    <div className="muted">{formatMoney(item.price)} each · {item.condition}</div>
                    {quantity > max && (
                      <p className="field-error" role="alert">
                        {max === 0 ? 'Sold out. Please remove it.' : `Only ${max} available now.`}
                      </p>
                    )}
                  </div>
                  <div className="line-actions">
                    {max > 0 && (
                      <QuantityStepper
                        value={quantity}
                        max={Math.max(max, 1)}
                        label={`Quantity of ${item.name}`}
                        onChange={(value) => setQuantity(item, value)}
                      />
                    )}
                    {quantity > max && max > 0 && (
                      <button type="button" className="btn btn-secondary" onClick={() => setQuantity(item, max)}>Change to {max}</button>
                    )}
                    <button type="button" className="btn btn-ghost" onClick={() => remove(item.id)}>Remove</button>
                  </div>
                </li>
              );
            })}
          </ul>
        </div>

        <aside className="summary-card" aria-labelledby="bag-summary">
          <header>
            <MoonIcon />
            <h2 id="bag-summary">Summary</h2>
          </header>
          <div className="rows">
            <div className="summary-row"><span>Items</span><span>{summary.units}</span></div>
            <div className="summary-row total"><span>Subtotal</span><span>{formatMoney(summary.subtotal)}</span></div>
            <p className="muted">Shipping is free between students. The final total is confirmed when you order.</p>
            <button type="button" className="btn btn-primary btn-block" disabled={blocked} onClick={() => navigate(PATHS.checkout)}>
              Checkout
            </button>
            <Link to={PATHS.shop} className="btn btn-ghost btn-block">Keep shopping</Link>
          </div>
        </aside>
      </div>
    </div>
  );
}
