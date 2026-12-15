import { Link } from 'react-router-dom';
import { PATHS } from '../routes';

export default function NotFoundPage() {
  return (
    <div className="container page-head">
      <h1>Page not found</h1>
      <p>This page does not exist.</p>
      <Link to={PATHS.home} className="btn btn-primary">Go home</Link>
    </div>
  );
}
