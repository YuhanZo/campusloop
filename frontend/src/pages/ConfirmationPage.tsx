import { useState } from 'react';
import { Link } from 'react-router-dom';
import { StarIcon } from '../components/layout/Ornaments';
import { useCheckout } from '../context/CheckoutContext';
import { PATHS } from '../routes';
import { formatMoney } from '../utils/money';

/** One-time sparkle burst positions (decorative; hidden when reduced motion is preferred). */
const SPARKLES = [
  { left: '12%', top: '22%', delay: 0 }, { left: '84%', top: '18%', delay: 120 }, { left: '22%', top: '72%', delay: 240 },
  { left: '76%', top: '66%', delay: 60 }, { left: '50%', top: '10%', delay: 180 }, { left: '6%', top: '48%', delay: 300 },
  { left: '92%', top: '44%', delay: 200 }, { left: '62%', top: '84%', delay: 90 },
];

export default function ConfirmationPage() {
  const { confirmation } = useCheckout();
  const [copied, setCopied] = useState(false);

  if (!confirmation) {
    return (
      <div className="container page-head">
        <h1>No recent order</h1>
        <p>Place an order and its confirmation will appear here.</p>
        <Link to={PATHS.shop} className="btn btn-primary">Browse listings</Link>
      </div>
    );
  }

  const copy = async () => {
    try {
      await navigator.clipboard.writeText(confirmation.confirmationNumber);
      setCopied(true);
    } catch {
      setCopied(false);
    }
  };

  return (
    <div className="container">
      <section className="confirm-hero" aria-labelledby="confirm-title">
        {SPARKLES.map((s, i) => (
          <span key={i} className="sparkle" style={{ left: s.left, top: s.top, animationDelay: `${s.delay}ms` }} aria-hidden="true">
            <StarIcon size={18} />
          </span>
        ))}
        <p className="eyebrow" style={{ color: 'var(--color-gold-on-night)' }}>Thank you</p>
        <h1 id="confirm-title">Order confirmed</h1>
        <p>Your confirmation number</p>
        <div className="confirm-number">{confirmation.confirmationNumber}</div>
        <p>
          <button type="button" className="btn btn-on-night" onClick={copy}>Copy number</button>
        </p>
        <p aria-live="polite">{copied ? 'Copied to clipboard.' : ''}</p>
      </section>

      <div className="receipt" style={{ marginTop: 'var(--space-6)' }}>
        <h2>Order summary</h2>
        <table>
          <caption className="visually-hidden">Items in order {confirmation.confirmationNumber}</caption>
          <thead>
            <tr><th scope="col">Item</th><th scope="col" className="amount">Qty</th><th scope="col" className="amount">Price</th><th scope="col" className="amount">Total</th></tr>
          </thead>
          <tbody>
            {confirmation.lines.map((line) => (
              <tr key={line.itemId}>
                <td>{line.name}</td>
                <td className="amount">{line.quantity}</td>
                <td className="amount">{formatMoney(line.unitPrice)}</td>
                <td className="amount">{formatMoney(line.lineTotal)}</td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr><td colSpan={3}>Charged (simulated)</td><td className="amount">{formatMoney(confirmation.total)}</td></tr>
          </tfoot>
        </table>
      </div>
      <p style={{ marginTop: 'var(--space-5)' }}>
        <Link to={PATHS.shop} className="btn btn-primary">Continue shopping</Link>
      </p>
    </div>
  );
}
