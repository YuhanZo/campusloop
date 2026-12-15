import { describe, expect, it } from 'vitest';
import { formatCardNumber } from './cardNumber';
import { stockLabel } from './stock';

describe('stockLabel', () => {
  it('describes stock the way a second-hand shop should', () => {
    expect(stockLabel(0)).toBe('Sold out');
    expect(stockLabel(1)).toBe('Only 1 left');
    expect(stockLabel(3)).toBe('Only 3 left');
    expect(stockLabel(4)).toBe('4 in stock');
  });
});

describe('formatCardNumber', () => {
  it('groups digits in fours and drops other characters', () => {
    expect(formatCardNumber('4111-1111 1111x1111')).toBe('4111 1111 1111 1111');
    expect(formatCardNumber('1'.repeat(25))).toHaveLength(23); // 19 digits + 4 spaces
  });
});
