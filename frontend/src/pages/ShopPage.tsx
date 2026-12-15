import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { getItems } from '../api/inventory';
import ItemCard from '../components/catalog/ItemCard';
import { useCatalog } from '../context/CatalogContext';
import type { Item } from '../models/types';
import { shopPath } from '../routes';

/** All listings, or a name search through the inventory API (?q=), with a category filter (?category=). */
export default function ShopPage() {
  const [params] = useSearchParams();
  const q = params.get('q')?.trim() ?? '';
  const category = params.get('category') ?? '';
  const catalog = useCatalog();

  const [results, setResults] = useState<Item[] | null>(null);
  const [searchFailed, setSearchFailed] = useState(false);
  useEffect(() => {
    if (!q) return;
    let ignore = false;
    setResults(null);
    setSearchFailed(false);
    getItems(q)
      .then((list) => !ignore && setResults(list))
      .catch(() => !ignore && setSearchFailed(true));
    return () => {
      ignore = true;
    };
  }, [q]);

  const source = q ? results : catalog.status === 'ready' ? catalog.items : null;
  const failed = q ? searchFailed : catalog.status === 'error';
  const categories = new Map(catalog.items.map((item) => [item.category.id, item.category.name]));
  const shown = (source ?? []).filter((item) => !category || item.category.id === category);

  return (
    <div className="container">
      <div className="page-head">
        <p className="eyebrow">Shop</p>
        <h1>{q ? `Results for “${q}”` : 'All listings'}</h1>
        <p>Every item is listed by a student seller. Condition grades: New, Like New, Good, Fair.</p>
      </div>

      <div className="filters" role="group" aria-label="Filter by category">
        <Link to={shopPath({ q: q || undefined })} className="chip" aria-current={!category ? 'true' : undefined}>All</Link>
        {[...categories].map(([id, name]) => (
          <Link key={id} to={shopPath({ q: q || undefined, category: id })} className="chip" aria-current={category === id ? 'true' : undefined}>
            {name}
          </Link>
        ))}
      </div>

      <div aria-live="polite">
        {failed && (
          <div className="alert alert-error">
            <p>We could not load listings. Please try again.</p>
            {!q && <button type="button" className="btn btn-secondary" onClick={catalog.refresh}>Try again</button>}
          </div>
        )}
        {!failed && source === null && <p className="muted">Loading listings…</p>}
        {!failed && source !== null && shown.length === 0 && (
          <div className="empty-state">
            <h2>No listings found</h2>
            <p className="muted">Try another search or category.</p>
            <Link to={shopPath()} className="btn btn-secondary">See all listings</Link>
          </div>
        )}
        {shown.length > 0 && (
          <>
            <p className="muted">{shown.length} {shown.length === 1 ? 'listing' : 'listings'}</p>
            <ul className="item-grid">
              {shown.map((item) => (
                <li key={item.id}><ItemCard item={item} /></li>
              ))}
            </ul>
          </>
        )}
      </div>
    </div>
  );
}
