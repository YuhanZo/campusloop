import type { Customer, Payment, Shipping } from '../models/types';
import { cardNumberDigits } from './cardNumber';
import { US_STATE_CODES } from './states';

/**
 * Client-side checks that mirror the order API (specs/api.md), so most mistakes are caught before
 * submitting. The server re-checks everything. Field names match the API's error paths.
 */
export type FieldErrors<T> = Partial<Record<keyof T, string>>;

function required(value: string, label: string, max: number): string | undefined {
  const text = value.trim();
  if (!text) return `${label} is required.`;
  if (text.length > max) return `${label} must be at most ${max} characters.`;
  return undefined;
}

function clean<T>(errors: FieldErrors<T>): FieldErrors<T> {
  return Object.fromEntries(Object.entries(errors).filter(([, v]) => v !== undefined)) as FieldErrors<T>;
}

export function validateCustomer(customer: Customer): FieldErrors<Customer> {
  const email = customer.email.trim();
  return clean<Customer>({
    name: required(customer.name, 'Name', 128),
    email: !email
      ? 'Email is required.'
      : email.length > 255
        ? 'Email must be at most 255 characters.'
        : /^[^\s@]+@[^\s@]+$/.test(email)
          ? undefined
          : 'Enter a valid email address.',
  });
}

export function validateShipping(shipping: Shipping): FieldErrors<Shipping> {
  const zip = shipping.zip.trim();
  return clean<Shipping>({
    recipientName: required(shipping.recipientName, 'Recipient name', 128),
    addressLine1: required(shipping.addressLine1, 'Address', 255),
    addressLine2: shipping.addressLine2.trim().length > 255 ? 'Address line 2 must be at most 255 characters.' : undefined,
    city: required(shipping.city, 'City', 64),
    state: US_STATE_CODES.has(shipping.state.trim().toUpperCase()) ? undefined : 'Choose a state.',
    zip: !zip ? 'ZIP code is required.' : /^\d{5}(-\d{4})?$/.test(zip) ? undefined : 'Use a 5-digit ZIP or ZIP+4 (12345 or 12345-6789).',
  });
}

/** MM/YY is valid through the end of that month. */
export function isExpired(mmYy: string, now: Date = new Date()): boolean {
  const match = /^(0[1-9]|1[0-2])\/(\d{2})$/.exec(mmYy.trim());
  if (!match) return false;
  const year = 2000 + Number(match[2]);
  const month = Number(match[1]);
  return year < now.getFullYear() || (year === now.getFullYear() && month < now.getMonth() + 1);
}

export function validatePayment(payment: Payment, now: Date = new Date()): FieldErrors<Payment> {
  const digits = cardNumberDigits(payment.cardNumber);
  const expiry = payment.expirationDate.trim();
  const cvv = payment.cvv.trim();
  return clean<Payment>({
    cardHolderName: required(payment.cardHolderName, 'Card holder name', 128),
    cardNumber: !digits ? 'Card number is required.' : /^\d{13,19}$/.test(digits) ? undefined : 'Card number must be 13-19 digits.',
    expirationDate: !expiry
      ? 'Expiration date is required.'
      : !/^(0[1-9]|1[0-2])\/\d{2}$/.test(expiry)
        ? 'Use MM/YY.'
        : isExpired(expiry, now)
          ? 'The card has expired.'
          : undefined,
    cvv: !cvv ? 'CVV is required.' : /^\d{3,4}$/.test(cvv) ? undefined : 'CVV must be 3-4 digits.',
  });
}

export function hasErrors(errors: object): boolean {
  return Object.keys(errors).length > 0;
}
