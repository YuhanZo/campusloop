import { useEffect, useRef, useState, type FormEvent } from 'react';
import { NavLink, useNavigate, useSearchParams } from 'react-router-dom';
import { useCheckout } from '../../context/CheckoutContext';
import { PATHS, shopPath } from '../../routes';
import { StarIcon } from './Ornaments';

export default function NavBar() {
  const { cart } = useCheckout();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [query, setQuery] = useState(params.get('q') ?? '');
  const units = cart.reduce((sum, line) => sum + line.quantity, 0);

  // Pop the count badge when it changes (purely decorative; the number is always readable).
  const [pop, setPop] = useState(false);
  const previous = useRef(units);
  useEffect(() => {
    if (units !== previous.current) {
      previous.current = units;
      setPop(true);
      const timer = setTimeout(() => setPop(false), 300);
      return () => clearTimeout(timer);
    }
  }, [units]);

  useEffect(() => {
    setQuery(params.get('q') ?? '');
  }, [params]);

  const search = (event: FormEvent) => {
    event.preventDefault();
    navigate(shopPath({ q: query.trim() || undefined }));
  };

  return (
    <header className="nav">
      <div className="container nav-inner">
        <NavLink to={PATHS.home} className="brand" aria-label="CampusLoop home">
          <StarIcon size={18} />
          CampusLoop
        </NavLink>
        <div className="nav-search">
          <form role="search" onSubmit={search}>
            <label htmlFor="site-search" className="visually-hidden">Search listings by name</label>
            <input
              id="site-search"
              type="search"
              placeholder="Search textbooks, sneakers, guitars…"
              value={query}
              maxLength={100}
              onChange={(e) => setQuery(e.target.value)}
            />
            <button type="submit" className="btn btn-primary">Search</button>
          </form>
        </div>
        <nav aria-label="Main" className="nav-links">
          <NavLink to={PATHS.shop} end>Shop</NavLink>
          <NavLink to={PATHS.about}>About</NavLink>
          <NavLink to={PATHS.contact}>Contact</NavLink>
          <NavLink to={PATHS.cart} className="cart-link">
            Bag
            <span className={`cart-count${pop ? ' pop' : ''}`} aria-label={`${units} ${units === 1 ? 'item' : 'items'} in bag`}>
              {units}
            </span>
          </NavLink>
        </nav>
      </div>
    </header>
  );
}
