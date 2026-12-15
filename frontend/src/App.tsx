import { BrowserRouter, Route, Routes } from 'react-router-dom';
import Layout from './components/layout/Layout';
import { CatalogProvider } from './context/CatalogContext';
import { CheckoutProvider } from './context/CheckoutContext';
import AboutPage from './pages/AboutPage';
import CartPage from './pages/CartPage';
import CheckoutPage from './pages/CheckoutPage';
import ConfirmationPage from './pages/ConfirmationPage';
import ContactPage from './pages/ContactPage';
import HomePage from './pages/HomePage';
import ItemPage from './pages/ItemPage';
import NotFoundPage from './pages/NotFoundPage';
import ShopPage from './pages/ShopPage';
import { PATHS } from './routes';

export default function App() {
  return (
    <BrowserRouter>
      <CatalogProvider>
        <CheckoutProvider>
          <Layout>
            <Routes>
              <Route path={PATHS.home} element={<HomePage />} />
              <Route path={PATHS.shop} element={<ShopPage />} />
              <Route path={PATHS.item} element={<ItemPage />} />
              <Route path={PATHS.cart} element={<CartPage />} />
              <Route path={PATHS.checkout} element={<CheckoutPage />} />
              <Route path={PATHS.confirmation} element={<ConfirmationPage />} />
              <Route path={PATHS.about} element={<AboutPage />} />
              <Route path={PATHS.contact} element={<ContactPage />} />
              <Route path="*" element={<NotFoundPage />} />
            </Routes>
          </Layout>
        </CheckoutProvider>
      </CatalogProvider>
    </BrowserRouter>
  );
}
