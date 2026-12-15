import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getItem } from '../api/inventory';
import ConditionBadge from '../components/catalog/ConditionBadge';
import QuantityStepper from '../components/catalog/QuantityStepper';
import StockChip from '../components/catalog/StockChip';
import { useCheckout } from '../context/CheckoutContext';
import type { Item } from '../models/types';
import { PATHS, shopPath } from '../routes';
import { maxQuantity } from '../utils/cart';
import { formatMoney } from '../utils/money';

type State = { kind: 'loading' } | { kind: 'ready'; item: Item } | { kind: 'missing' } | { kind: 'error' };

function initials(name: string): string {
  return name.split(/\s+/).map((part) => part[0]).join('').slice(0, 2).toUpperCase();
}

/** One listing, fetched by ID from the inventory API, so stock is current. */
export default function ItemPage() {
  const { itemId = '' } = useParams();
  const { cart, add } = useCheckout();
  const [state, setState] = useState<State>({ kind: 'loading' });
  const [quantity, setQuantity] = useState(1);
  const [added, setAdded] = useState<number | null>(null);

  useEffect(() => {
    let ignore = false;
    setState({ kind: 'loading' });
    setAdded(null);
    setQuantity(1);
    getItem(itemId)
      .then((item) => !ignore && setState(item ? { kind: 'ready', item } : { kind: 'missing' }))
      .catch(() => !ignore && setState({ kind: 'error' }));
    return () => {
      ignore = true;
    };
  }, [itemId]);

  if (state.kind === 'loading') return <p className="container page-head muted">Loading listing…</p>;
  if (state.kind !== 'ready') {
    return (
      <div className="container page-head">
        <h1>{state.kind === 'missing' ? 'Listing not found' : 'Something went wrong'}</h1>
        <p>{state.kind === 'missing' ? 'This listing does not exist or was removed.' : 'We could not load this listing. Please try again.'}</p>
        <Link to={PATHS.shop} className="btn btn-secondary">Back to shop</Link>
      </div>
    );
  }

  const { item } = state;
  const inBag = cart.find((line) => line.itemId === item.id)?.quantity ?? 0;
  const canAdd = Math.max(0, maxQuantity(item) - inBag);
  const soldOut = item.availableQuantity <= 0;

  const addToBag = () => {
    add(item, quantity);
    setAdded(quantity);
    setQuantity(1);
  };

  return (
    <div className="container">
      <Link to={shopPath({ category: item.category.id })} className="back-link">← {item.category.name}</Link>
      <div className="item-detail">
        <div className="gallery">
          {item.imageUrl && <img src={item.imageUrl} alt={item.name} width={800} height={800} />}
        </div>
        <div>
          <p className="eyebrow">{item.category.name}</p>
          <h1>{item.name}</h1>
          <p className="price-lg">{formatMoney(item.price)}</p>
          <div className="meta">
            <ConditionBadge condition={item.condition} />
            <StockChip availableQuantity={item.availableQuantity} />
          </div>
          <p>{item.description}</p>

          <div className="buy-box">
            {soldOut ? (
              <>
                <button type="button" className="btn btn-primary" disabled>Sold out</button>
                <span className="muted">This item has already found a new owner.</span>
              </>
            ) : canAdd === 0 ? (
              <>
                <Link to={PATHS.cart} className="btn btn-secondary">View bag</Link>
                <span className="muted">All {inBag} available {inBag === 1 ? 'unit is' : 'units are'} already in your bag.</span>
              </>
            ) : (
              <>
                {canAdd > 1 && (
                  <QuantityStepper value={Math.min(quantity, canAdd)} max={canAdd} label={`Quantity of ${item.name}`} onChange={setQuantity} />
                )}
                <button type="button" className="btn btn-primary" onClick={addToBag}>Add to bag</button>
              </>
            )}
          </div>
          <p aria-live="polite" className="muted">
            {added !== null && (
              <>
                Added {added} to your bag. <Link to={PATHS.cart}>View bag</Link>
              </>
            )}
          </p>

          <h2 className="eyebrow">Sold by</h2>
          <div className="seller-card">
            <span className="avatar" aria-hidden="true">{initials(item.seller.displayName)}</span>
            <div>
              <strong>{item.seller.displayName}</strong>
              <div className="muted">{item.seller.major} · {item.seller.classYear}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
