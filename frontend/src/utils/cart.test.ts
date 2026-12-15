import { describe, expect, it } from 'vitest';
import type { Item } from '../models/types';
import { addToCart, clampQuantity, maxQuantity, summarizeCart } from './cart';

function item(id: string, price: number, availableQuantity: number): Item {
  return {
    id, name: id, description: '', condition: 'Good', price, availableQuantity, imageUrl: null,
    category: { id: 'c', name: 'C' }, seller: { id: 1, displayName: 'S', major: 'M', classYear: 'Junior' },
  };
}

// AC-04: quantity stays between 1 and available stock; totals update.
describe('cart quantities', () => {
  it('caps the maximum at stock and at the 99-unit API limit', () => {
    expect(maxQuantity(item('a', 1, 3))).toBe(3);
    expect(maxQuantity(item('a', 1, 500))).toBe(99);
    expect(maxQuantity(item('a', 1, 0))).toBe(0);
  });
  it('clamps requested quantities into [1, max]', () => {
    const three = item('a', 1, 3);
    expect(clampQuantity(0, three)).toBe(1);
    expect(clampQuantity(7, three)).toBe(3);
    expect(clampQuantity(2.9, three)).toBe(2);
    expect(clampQuantity(Number.NaN, three)).toBe(1);
  });
  it('merges repeated adds into one line without exceeding stock', () => {
    const three = item('a', 1, 3);
    let cart = addToCart([], three, 2);
    cart = addToCart(cart, three, 5);
    expect(cart).toEqual([{ itemId: 'a', quantity: 3 }]);
  });
  it('does not add a sold-out item', () => {
    expect(addToCart([], item('a', 1, 0), 1)).toEqual([]);
  });
});

describe('summarizeCart', () => {
  it('totals in cents so 0.1 + 0.2 style errors cannot appear', () => {
    const items = new Map([['a', item('a', 0.1, 5)], ['b', item('b', 0.2, 5)], ['c', item('c', 45, 5)]]);
    const summary = summarizeCart([{ itemId: 'a', quantity: 1 }, { itemId: 'b', quantity: 1 }, { itemId: 'c', quantity: 2 }], items);
    expect(summary.subtotal).toBe(90.3);
    expect(summary.units).toBe(4);
    expect(summary.lines.map((l) => l.lineTotal)).toEqual([0.1, 0.2, 90]);
  });
  it('reports lines whose item is no longer listed', () => {
    const summary = summarizeCart([{ itemId: 'gone', quantity: 1 }], new Map());
    expect(summary.missing).toEqual(['gone']);
    expect(summary.subtotal).toBe(0);
  });
});

describe('cartProblems', () => {
  it('finds unlisted items and lines above current stock', async () => {
    const { cartProblems, hasProblems } = await import('./cart');
    const items = new Map([['a', item('a', 1, 1)], ['b', item('b', 1, 5)], ['c', item('c', 1, 0)]]);
    const problems = cartProblems([{ itemId: 'a', quantity: 2 }, { itemId: 'b', quantity: 2 }, { itemId: 'c', quantity: 1 }, { itemId: 'gone', quantity: 1 }], items);
    expect(problems.missing).toEqual(['gone']);
    expect(problems.overStock.map((p) => [p.item.id, p.quantity, p.max])).toEqual([['a', 2, 1], ['c', 1, 0]]);
    expect(hasProblems(problems)).toBe(true);
    expect(hasProblems(cartProblems([{ itemId: 'b', quantity: 5 }], items))).toBe(false);
  });
});
