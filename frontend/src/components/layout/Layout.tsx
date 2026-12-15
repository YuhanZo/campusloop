import { useEffect, type ReactNode } from 'react';
import { useLocation } from 'react-router-dom';
import Footer from './Footer';
import NavBar from './NavBar';

export default function Layout({ children }: { children: ReactNode }) {
  const { pathname } = useLocation();
  // New page starts at the top. Block body: in current Chrome scrollTo returns a Promise, and an
  // effect must return nothing or a cleanup function.
  useEffect(() => {
    window.scrollTo(0, 0);
  }, [pathname]);

  return (
    <div className="app">
      <a href="#main" className="skip-link">Skip to content</a>
      <NavBar />
      <main id="main" tabIndex={-1}>
        {children}
      </main>
      <Footer />
    </div>
  );
}
