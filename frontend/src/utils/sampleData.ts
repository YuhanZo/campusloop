import type { Customer, Payment, Shipping } from '../models/types';

/**
 * Synthetic checkout data for demos and testing (the final requires synthetic data only).
 * 4111 1111 1111 1111 is the well-known test card number; no real card is ever used or charged.
 */
export const SAMPLE_CUSTOMER: Customer = { name: 'Jordan Lee', email: 'jordan.lee@example.edu' };

export const SAMPLE_SHIPPING: Shipping = {
  recipientName: 'Jordan Lee',
  addressLine1: '100 Campus Loop Dr',
  addressLine2: 'Dorm B, Room 214',
  city: 'Columbus',
  state: 'OH',
  zip: '43210',
};

export const TEST_CARD_NUMBER = '4111 1111 1111 1111';

/** A test card that expires in December of next year, so it is always valid. */
export function sampleCard(cardHolderName: string, now: Date = new Date()): Payment {
  const year = String((now.getFullYear() + 1) % 100).padStart(2, '0');
  return { cardHolderName: cardHolderName || SAMPLE_CUSTOMER.name, cardNumber: TEST_CARD_NUMBER, expirationDate: `12/${year}`, cvv: '123' };
}
