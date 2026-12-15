import { Link } from 'react-router-dom';
import ItemCard from '../components/catalog/ItemCard';
import { MoonIcon, SectionTitle } from '../components/layout/Ornaments';
import { useCatalog } from '../context/CatalogContext';
import { PATHS, shopPath } from '../routes';

export default function HomePage() {
  const { items, status } = useCatalog();

  const categories = new Map<string, { name: string; count: number }>();
  for (const item of items) {
    const entry = categories.get(item.category.id) ?? { name: item.category.name, count: 0 };
    entry.count += 1;
    categories.set(item.category.id, entry);
  }
  const fresh = items.filter((item) => item.availableQuantity > 0).slice(-4).reverse();

  return (
    <>
      <section className="hero">
        <div className="container hero-inner">
          <div>
            <p className="eyebrow">By students, for students</p>
            <h1>Give your things a second semester.</h1>
            <p className="lead">
              CampusLoop is the marketplace where students buy and sell what they no longer need: textbooks, dorm
              gear, consoles, sneakers and fandom finds, from people who share your campus and your interests.
            </p>
            <div className="hero-actions">
              <Link to={PATHS.shop} className="btn btn-primary">Browse listings</Link>
              <Link to={PATHS.about} className="btn btn-secondary">Why CampusLoop</Link>
            </div>
          </div>
          <aside className="hero-dusk" aria-labelledby="how-it-works">
            <span className="moon"><MoonIcon size={28} /></span>
            <h2 id="how-it-works">How it works</h2>
            <ol>
              <li><strong>Find it.</strong> Every listing comes from a fellow student, with an honest condition grade.</li>
              <li><strong>Bag it.</strong> Add what you need; stock is checked again when you order.</li>
              <li><strong>Ship it.</strong> Check out once and get a confirmation number right away.</li>
            </ol>
          </aside>
        </div>
      </section>

      <section className="section container" aria-label="Categories">
        <SectionTitle eyebrow="Shop by interest" title="What students are trading" />
        {status === 'error' && <p className="alert alert-error">We could not load categories right now.</p>}
        <div className="category-grid">
          {[...categories].map(([id, { name, count }]) => (
            <Link key={id} to={shopPath({ category: id })} className="category-tile">
              <strong>{name}</strong>
              <span>{count} {count === 1 ? 'listing' : 'listings'}</span>
            </Link>
          ))}
        </div>
      </section>

      {fresh.length > 0 && (
        <section className="section container" aria-label="Fresh on the loop">
          <SectionTitle eyebrow="Just listed" title="Fresh on the loop" />
          <ul className="item-grid">
            {fresh.map((item) => (
              <li key={item.id}><ItemCard item={item} /></li>
            ))}
          </ul>
        </section>
      )}
    </>
  );
}
