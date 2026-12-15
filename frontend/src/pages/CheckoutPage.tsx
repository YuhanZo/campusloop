import { useEffect, useRef, useState, type FormEvent } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import type { OrderResult } from '../api/orders';
import CheckoutSteps from '../components/checkout/CheckoutSteps';
import Field from '../components/checkout/Field';
import { MoonIcon } from '../components/layout/Ornaments';
import { useCatalog } from '../context/CatalogContext';
import { useCheckout } from '../context/CheckoutContext';
import type { Customer, Payment, Shipping } from '../models/types';
import { PATHS } from '../routes';
import { cartProblems, hasProblems, summarizeCart } from '../utils/cart';
import { formatCardNumber } from '../utils/cardNumber';
import { formatMoney } from '../utils/money';
import { SAMPLE_CUSTOMER, SAMPLE_SHIPPING, sampleCard } from '../utils/sampleData';
import { US_STATES } from '../utils/states';
import { hasErrors, validateCustomer, validatePayment, validateShipping, type FieldErrors } from '../utils/validation';

/** Splits the API's field paths (customer.email, shipping.zip, ...) into per-form errors. */
function splitServerErrors(fieldErrors: Record<string, string>) {
  const out = { customer: {} as Record<string, string>, shipping: {} as Record<string, string>, payment: {} as Record<string, string>, other: [] as string[] };
  for (const [path, message] of Object.entries(fieldErrors)) {
    const [section, field] = path.split('.');
    if ((section === 'customer' || section === 'shipping' || section === 'payment') && field) out[section][field] = message;
    else out.other.push(message);
  }
  return out;
}

/** Card expiry typed as digits becomes MM/YY. */
function formatExpiry(value: string): string {
  const digits = value.replace(/\D/g, '').slice(0, 4);
  return digits.length > 2 ? `${digits.slice(0, 2)}/${digits.slice(2)}` : digits;
}

export default function CheckoutPage() {
  const { itemsById } = useCatalog();
  const checkout = useCheckout();
  const navigate = useNavigate();
  const [step, setStep] = useState(0);
  const [customerErrors, setCustomerErrors] = useState<FieldErrors<Customer>>({});
  const [shippingErrors, setShippingErrors] = useState<FieldErrors<Shipping>>({});
  const [paymentErrors, setPaymentErrors] = useState<FieldErrors<Payment>>({});
  const [outcome, setOutcome] = useState<OrderResult | null>(null);
  const headingRef = useRef<HTMLHeadingElement>(null);
  const alertRef = useRef<HTMLDivElement>(null);

  // Bring a new error or shortage alert into view (below the sticky navigation bar).
  useEffect(() => {
    if (outcome) alertRef.current?.scrollIntoView({ block: 'start' });
  }, [outcome]);

  // Move focus to the new step for keyboard and screen-reader users.
  useEffect(() => {
    headingRef.current?.focus();
  }, [step]);

  if (checkout.cart.length === 0) {
    if (checkout.confirmation) return <Navigate to={PATHS.confirmation} replace />;
    return (
      <div className="container page-head">
        <h1>Checkout</h1>
        <div className="empty-state">
          <h2>Your bag is empty</h2>
          <Link to={PATHS.shop} className="btn btn-primary">Browse listings</Link>
        </div>
      </div>
    );
  }

  const summary = summarizeCart(checkout.cart, itemsById);
  // Same rule as the bag page: an unlisted item or a line above current stock blocks the order,
  // so the summary and total always match what would be submitted.
  const problems = cartProblems(checkout.cart, itemsById);
  const blocked = hasProblems(problems) || summary.lines.length === 0;
  const { customer, shipping, payment } = checkout;

  const go = (next: number) => {
    setOutcome(null);
    setStep(next);
  };

  const submitCustomer = (e: FormEvent) => {
    e.preventDefault();
    const errors = validateCustomer(customer);
    setCustomerErrors(errors);
    if (!hasErrors(errors)) {
      // Prefill the recipient the first time, which is the common case.
      if (!shipping.recipientName) checkout.setShipping({ ...shipping, recipientName: customer.name.trim() });
      go(1);
    }
  };
  const submitShipping = (e: FormEvent) => {
    e.preventDefault();
    const errors = validateShipping(shipping);
    setShippingErrors(errors);
    if (!hasErrors(errors)) {
      if (!payment.cardHolderName) checkout.setPayment({ ...payment, cardHolderName: customer.name.trim() });
      go(2);
    }
  };
  const submitPayment = (e: FormEvent) => {
    e.preventDefault();
    const errors = validatePayment(payment);
    setPaymentErrors(errors);
    if (!hasErrors(errors)) go(3);
  };

  const placeOrder = async () => {
    // Re-check everything; jump back to the first step that needs attention.
    const c = validateCustomer(customer);
    const s = validateShipping(shipping);
    const p = validatePayment(payment);
    setCustomerErrors(c);
    setShippingErrors(s);
    setPaymentErrors(p);
    if (hasErrors(c)) return go(0);
    if (hasErrors(s)) return go(1);
    if (hasErrors(p)) return go(2);

    const result = await checkout.submit();
    if (result.kind === 'confirmed') {
      navigate(PATHS.confirmation);
      return;
    }
    if (result.kind === 'invalid') {
      const server = splitServerErrors(result.fieldErrors);
      setCustomerErrors(server.customer);
      setShippingErrors(server.shipping);
      setPaymentErrors(server.payment);
      const first = hasErrors(server.customer) ? 0 : hasErrors(server.shipping) ? 1 : hasErrors(server.payment) ? 2 : 3;
      setStep(first);
    }
    setOutcome(result);
  };

  /** After fixing one short line, keep the alert for the others. */
  const resolveShortage = (itemId: string) =>
    setOutcome((current) => {
      if (current?.kind !== 'insufficientStock') return current;
      const shortages = current.shortages.filter((s) => s.itemId !== itemId);
      return shortages.length > 0 ? { ...current, shortages } : null;
    });

  const outcomeAlert = outcome && outcome.kind !== 'confirmed' && (
    <div ref={alertRef} className={`alert ${outcome.kind === 'insufficientStock' ? 'alert-warning' : 'alert-error'}`} role="alert">
      {outcome.kind === 'insufficientStock' ? (
        <>
          <h2>Some items just sold out</h2>
          <p>Nothing was charged and your order was not placed. Update your bag and try again:</p>
          <ul>
            {outcome.shortages.map((s) => {
              const item = itemsById.get(s.itemId);
              return (
                <li key={s.itemId}>
                  {item?.name ?? s.itemId}: you asked for {s.requested}, {s.available === 0 ? 'none are' : `only ${s.available} ${s.available === 1 ? 'is' : 'are'}`} left.{' '}
                  {item && s.available > 0 ? (
                    <button type="button" className="btn btn-ghost" onClick={() => { checkout.setQuantity(item, s.available); resolveShortage(s.itemId); }}>
                      Change to {s.available}
                    </button>
                  ) : (
                    <button type="button" className="btn btn-ghost" onClick={() => { checkout.remove(s.itemId); resolveShortage(s.itemId); }}>
                      Remove
                    </button>
                  )}
                </li>
              );
            })}
          </ul>
        </>
      ) : outcome.kind === 'invalid' ? (
        <>
          <h2>Please check your details</h2>
          <p>Some fields need attention; they are marked below.</p>
          {Object.entries(outcome.fieldErrors).filter(([k]) => !/^(customer|shipping|payment)\./.test(k)).map(([k, v]) => (
            <p key={k}>{v}</p>
          ))}
        </>
      ) : (
        <p>{outcome.message}</p>
      )}
    </div>
  );

  // Items already listed in an open shortage alert are fixed there; every other problem shows here.
  const inShortageAlert = new Set(outcome?.kind === 'insufficientStock' ? outcome.shortages.map((s) => s.itemId) : []);
  const otherProblems = {
    missing: problems.missing.filter((id) => !inShortageAlert.has(id)),
    overStock: problems.overStock.filter((p) => !inShortageAlert.has(p.item.id)),
  };
  const problemsAlert = hasProblems(otherProblems) && (
    <div className="alert alert-warning" role="alert">
      <h2>Your bag changed</h2>
      <p>Fix these items before placing your order:</p>
      <ul>
        {otherProblems.missing.map((id) => (
          <li key={id}>
            An item ({id}) is no longer listed.{' '}
            <button type="button" className="btn btn-ghost" onClick={() => {
              checkout.remove(id);
              // Clear only the "item not found" message; an open shortage alert lists other items.
              setOutcome((current) => (current?.kind === 'itemNotFound' ? null : current));
            }}>Remove</button>
          </li>
        ))}
        {otherProblems.overStock.map(({ item, quantity, max }) => (
          <li key={item.id}>
            {item.name}: you have {quantity}, {max === 0 ? 'none are' : `only ${max} ${max === 1 ? 'is' : 'are'}`} left.{' '}
            {max > 0 ? (
              <button type="button" className="btn btn-ghost" onClick={() => checkout.setQuantity(item, max)}>Change to {max}</button>
            ) : (
              <button type="button" className="btn btn-ghost" onClick={() => checkout.remove(item.id)}>Remove</button>
            )}
          </li>
        ))}
      </ul>
    </div>
  );

  return (
    <div className="container">
      <div className="page-head">
        <h1>Checkout</h1>
      </div>
      <CheckoutSteps current={step} />
      <div className="checkout-layout">
        <div className="step-panel" key={step}>
          {outcomeAlert}
          {problemsAlert}

          {step === 0 && (
            <form className="form-card" onSubmit={submitCustomer} noValidate>
              <h2 ref={headingRef} tabIndex={-1}>About you</h2>
              <p className="muted">
                Use made-up details: this is a demo store.{' '}
                <button type="button" className="btn btn-ghost" onClick={() => checkout.setCustomer(SAMPLE_CUSTOMER)}>Fill sample details</button>
              </p>
              <Field id="customer-name" label="Full name" autoComplete="off" maxLength={128} value={customer.name}
                error={customerErrors.name} onValue={(name) => checkout.setCustomer({ ...customer, name })} />
              <Field id="customer-email" label="Email" type="email" autoComplete="off" maxLength={255} value={customer.email}
                error={customerErrors.email} onValue={(email) => checkout.setCustomer({ ...customer, email })} />
              <div className="form-actions">
                <Link to={PATHS.cart} className="btn btn-ghost">Back to bag</Link>
                <button type="submit" className="btn btn-primary">Continue to shipping</button>
              </div>
            </form>
          )}

          {step === 1 && (
            <form className="form-card" onSubmit={submitShipping} noValidate>
              <h2 ref={headingRef} tabIndex={-1}>Shipping address</h2>
              <p className="muted">
                Use a made-up address.{' '}
                <button type="button" className="btn btn-ghost" onClick={() => checkout.setShipping(SAMPLE_SHIPPING)}>Fill sample address</button>
              </p>
              <Field id="ship-name" label="Recipient name" autoComplete="off" maxLength={128} value={shipping.recipientName}
                error={shippingErrors.recipientName} onValue={(recipientName) => checkout.setShipping({ ...shipping, recipientName })} />
              <Field id="ship-line1" label="Address" autoComplete="off" maxLength={255} value={shipping.addressLine1}
                error={shippingErrors.addressLine1} onValue={(addressLine1) => checkout.setShipping({ ...shipping, addressLine1 })} />
              <Field id="ship-line2" label="Apartment, suite, dorm room" optional autoComplete="off" maxLength={255}
                value={shipping.addressLine2} error={shippingErrors.addressLine2} onValue={(addressLine2) => checkout.setShipping({ ...shipping, addressLine2 })} />
              <div className="field-row cols-3">
                <Field id="ship-city" label="City" autoComplete="off" maxLength={64} value={shipping.city}
                  error={shippingErrors.city} onValue={(city) => checkout.setShipping({ ...shipping, city })} />
                <div className="field">
                  <label htmlFor="ship-state">State</label>
                  <select id="ship-state" autoComplete="off" value={shipping.state}
                    aria-invalid={shippingErrors.state ? true : undefined} aria-describedby={shippingErrors.state ? 'ship-state-error' : undefined}
                    onChange={(e) => checkout.setShipping({ ...shipping, state: e.target.value })}>
                    <option value="">Choose…</option>
                    {US_STATES.map((s) => <option key={s.code} value={s.code}>{s.name}</option>)}
                  </select>
                  {shippingErrors.state && <p id="ship-state-error" className="field-error">{shippingErrors.state}</p>}
                </div>
                <Field id="ship-zip" label="ZIP code" autoComplete="off" inputMode="numeric" maxLength={10} value={shipping.zip}
                  error={shippingErrors.zip} onValue={(zip) => checkout.setShipping({ ...shipping, zip })} />
              </div>
              <div className="form-actions">
                <button type="button" className="btn btn-ghost" onClick={() => go(0)}>Back</button>
                <button type="submit" className="btn btn-primary">Continue to payment</button>
              </div>
            </form>
          )}

          {step === 2 && (
            <form className="form-card" onSubmit={submitPayment} noValidate>
              <h2 ref={headingRef} tabIndex={-1}>Payment</h2>
              <p className="muted">
                Simulated payment: no card is charged and card details are never stored. Do not enter a real card; use the
                test card 4111 1111 1111 1111 with any future date and any 3-digit CVV.{' '}
                <button type="button" className="btn btn-ghost" onClick={() => checkout.setPayment(sampleCard(customer.name.trim()))}>Fill test card</button>
              </p>
              <Field id="card-name" label="Name on card" autoComplete="off" maxLength={128} value={payment.cardHolderName}
                error={paymentErrors.cardHolderName} onValue={(cardHolderName) => checkout.setPayment({ ...payment, cardHolderName })} />
              <Field id="card-number" label="Card number" autoComplete="off" inputMode="numeric" maxLength={23} value={payment.cardNumber}
                error={paymentErrors.cardNumber} onValue={(v) => checkout.setPayment({ ...payment, cardNumber: formatCardNumber(v) })} />
              <div className="field-row cols-2">
                <Field id="card-exp" label="Expiration (MM/YY)" autoComplete="off" inputMode="numeric" placeholder="MM/YY" maxLength={5}
                  value={payment.expirationDate} error={paymentErrors.expirationDate}
                  onValue={(v) => checkout.setPayment({ ...payment, expirationDate: formatExpiry(v) })} />
                <Field id="card-cvv" label="CVV" autoComplete="off" inputMode="numeric" maxLength={4} value={payment.cvv}
                  error={paymentErrors.cvv} onValue={(v) => checkout.setPayment({ ...payment, cvv: v.replace(/\D/g, '').slice(0, 4) })} />
              </div>
              <div className="form-actions">
                <button type="button" className="btn btn-ghost" onClick={() => go(1)}>Back</button>
                <button type="submit" className="btn btn-primary">Review order</button>
              </div>
            </form>
          )}

          {step === 3 && (
            <div className="form-card">
              <h2 ref={headingRef} tabIndex={-1}>Review your order</h2>
              <div className="receipt">
                <table>
                  <caption className="visually-hidden">Order summary</caption>
                  <thead>
                    <tr><th scope="col">Item</th><th scope="col" className="amount">Qty</th><th scope="col" className="amount">Price</th><th scope="col" className="amount">Total</th></tr>
                  </thead>
                  <tbody>
                    {summary.lines.map((line) => (
                      <tr key={line.item.id}>
                        <td>{line.item.name}</td>
                        <td className="amount">{line.quantity}</td>
                        <td className="amount">{formatMoney(line.item.price)}</td>
                        <td className="amount">{formatMoney(line.lineTotal)}</td>
                      </tr>
                    ))}
                  </tbody>
                  <tfoot>
                    <tr><td colSpan={3}>Order total</td><td className="amount">{formatMoney(summary.subtotal)}</td></tr>
                  </tfoot>
                </table>
              </div>
              <div className="review-sections">
                <section>
                  <h3>Customer</h3>
                  <p>{customer.name}<br />{customer.email}</p>
                  <button type="button" className="btn btn-ghost" onClick={() => go(0)}>Edit</button>
                </section>
                <section>
                  <h3>Ship to</h3>
                  <p>
                    {shipping.recipientName}<br />{shipping.addressLine1}
                    {shipping.addressLine2 && <><br />{shipping.addressLine2}</>}
                    <br />{shipping.city}, {shipping.state} {shipping.zip}
                  </p>
                  <button type="button" className="btn btn-ghost" onClick={() => go(1)}>Edit</button>
                </section>
                <section>
                  <h3>Payment</h3>
                  <p>{payment.cardHolderName}<br />Card ending {payment.cardNumber.replace(/\D/g, '').slice(-4)}</p>
                  <button type="button" className="btn btn-ghost" onClick={() => go(2)}>Edit</button>
                </section>
              </div>
              <div className="form-actions">
                <button type="button" className="btn btn-ghost" onClick={() => go(2)}>Back</button>
                <button type="button" className="btn btn-primary" onClick={placeOrder} disabled={checkout.placing || blocked}>
                  {checkout.placing ? 'Placing order…' : `Place order · ${formatMoney(summary.subtotal)}`}
                </button>
              </div>
            </div>
          )}
        </div>

        <aside className="summary-card" aria-labelledby="checkout-summary">
          <header>
            <MoonIcon />
            <h2 id="checkout-summary">Your bag</h2>
          </header>
          <div className="rows">
            {summary.lines.map((line) => (
              <div key={line.item.id} className="summary-row">
                <span>{line.item.name} × {line.quantity}</span>
                <span>{formatMoney(line.lineTotal)}</span>
              </div>
            ))}
            <div className="summary-row total"><span>Total</span><span>{formatMoney(summary.subtotal)}</span></div>
          </div>
        </aside>
      </div>
    </div>
  );
}
