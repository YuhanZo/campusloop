import { describe, expect, it } from 'vitest';
import { sampleCard, SAMPLE_CUSTOMER, SAMPLE_SHIPPING } from './sampleData';
import { validateCustomer, validatePayment, validateShipping } from './validation';

describe('sample data', () => {
  it('passes every checkout rule, so the demo buttons always lead to a valid order', () => {
    const now = new Date(2026, 11, 31);
    expect(validateCustomer(SAMPLE_CUSTOMER)).toEqual({});
    expect(validateShipping(SAMPLE_SHIPPING)).toEqual({});
    expect(validatePayment(sampleCard('Jordan Lee', now), now)).toEqual({});
    expect(sampleCard('', now)).toMatchObject({ cardHolderName: 'Jordan Lee', expirationDate: '12/27', cvv: '123' });
  });
});
