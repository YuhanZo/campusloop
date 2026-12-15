import { Link } from 'react-router-dom';
import { PATHS } from '../../routes';
import { StarIcon } from './Ornaments';

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container footer-grid">
        <div>
          <Link to={PATHS.home} className="brand">
            <StarIcon size={18} /> CampusLoop
          </Link>
          <p>Second-hand finds from students, for students. Keep good things in the loop.</p>
        </div>
        <nav aria-label="Footer">
          <h2>Explore</h2>
          <ul>
            <li><Link to={PATHS.shop}>Shop all listings</Link></li>
            <li><Link to={PATHS.cart}>Your bag</Link></li>
          </ul>
        </nav>
        <div>
          <h2>Company</h2>
          <ul>
            <li><Link to={PATHS.about}>About us</Link></li>
            <li><Link to={PATHS.contact}>Contact &amp; support</Link></li>
          </ul>
        </div>
      </div>
      <p className="container footer-note">
        CampusLoop is a fictional store built for a CSE 5234 course project. All people, listings and orders are
        synthetic; no real payments are made.
      </p>
    </footer>
  );
}
