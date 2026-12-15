import { describe, expect, it } from 'vitest';
import { isExpired, validateCustomer, validatePayment, validateShipping } from './validation';

// AC-07: specific, field-level messages that match the order API's rules.
const NOW = new Date(2026, 11, 15); // 15 December 2026

describe('validateCustomer', () => {
  it('accepts a valid customer', () => {
    expect(validateCustomer({ name: 'Alex Kim', email: 'alex@example.edu' })).toEqual({});
  });
  it('requires both fields and a plausible email', () => {
    expect(validateCustomer({ name: ' ', email: '' })).toEqual({ name: 'Name is required.', email: 'Email is required.' });
    expect(validateCustomer({ name: 'A', email: 'not-an-email' }).email).toBe('Enter a valid email address.');
  });
  it('enforces the database column lengths', () => {
    expect(validateCustomer({ name: 'n'.repeat(129), email: 'a@b' }).name).toBe('Name must be at most 128 characters.');
    expect(validateCustomer({ name: 'n'.repeat(128), email: 'a@b' })).toEqual({});
  });
});

describe('validateShipping', () => {
  const valid = { recipientName: 'Alex', addressLine1: '1 College Rd', addressLine2: '', city: 'Columbus', state: 'OH', zip: '43210' };
  it('accepts ZIP and ZIP+4 with an optional second line', () => {
    expect(validateShipping(valid)).toEqual({});
    expect(validateShipping({ ...valid, zip: '43210-1234' })).toEqual({});
  });
  it('rejects a short ZIP, an unknown state and a long city', () => {
    const errors = validateShipping({ ...valid, zip: '123', state: 'XX', city: 'c'.repeat(65) });
    expect(errors).toEqual({
      zip: 'Use a 5-digit ZIP or ZIP+4 (12345 or 12345-6789).',
      state: 'Choose a state.',
      city: 'City must be at most 64 characters.',
    });
  });
});

describe('validatePayment', () => {
  const valid = { cardHolderName: 'Alex Kim', cardNumber: '4111 1111 1111 1111', expirationDate: '12/26', cvv: '123' };
  it('accepts a card valid through the current month', () => {
    expect(validatePayment(valid, NOW)).toEqual({});
  });
  it('rejects an expired card, a short number and a bad CVV', () => {
    expect(validatePayment({ ...valid, expirationDate: '11/26', cardNumber: '4111', cvv: '12' }, NOW)).toEqual({
      expirationDate: 'The card has expired.',
      cardNumber: 'Card number must be 13-19 digits.',
      cvv: 'CVV must be 3-4 digits.',
    });
  });
  it('rejects a month that does not exist', () => {
    expect(validatePayment({ ...valid, expirationDate: '13/30' }, NOW).expirationDate).toBe('Use MM/YY.');
  });
});

describe('isExpired', () => {
  it('compares year and month', () => {
    expect(isExpired('12/26', NOW)).toBe(false);
    expect(isExpired('01/27', NOW)).toBe(false);
    expect(isExpired('11/26', NOW)).toBe(true);
    expect(isExpired('12/25', NOW)).toBe(true);
  });
});
