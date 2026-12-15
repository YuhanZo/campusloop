import type { CartLine, Item } from '../models/types';
import { toCents } from './money';

/** Same limit as the order API: at most 99 units of one item. */
export const MAX_UNITS_PER_ITEM = 99;

/** The most of this item one order can hold: its stock, capped at the API limit. */
export function maxQuantity(item: Pick<Item, 'availableQuantity'>): number {
  return Math.max(0, Math.min(item.availableQuantity, MAX_UNITS_PER_ITEM));
}

/** Keeps a requested quantity between 1 and the item's maximum. */
export function clampQuantity(requested: number, item: Pick<Item, 'availableQuantity'>): number {
  const max = maxQuantity(item);
  if (!Number.isFinite(requested)) return Math.min(1, max);
  return Math.max(Math.min(1, max), Math.min(Math.trunc(requested), max));
}

/** Adds `quantity` of an item, merging with an existing line and respecting the item's maximum. */
export function addToCart(cart: CartLine[], item: Pick<Item, 'id' | 'availableQuantity'>, quantity: number): CartLine[] {
  const existing = cart.find((line) => line.itemId === item.id)?.quantity ?? 0;
  const next = Math.min(existing + Math.max(0, Math.trunc(quantity)), maxQuantity(item));
  if (next <= 0) return cart;
  return existing > 0
    ? cart.map((line) => (line.itemId === item.id ? { ...line, quantity: next } : line))
    : [...cart, { itemId: item.id, quantity: next }];
}

export interface PricedCartLine {
  item: Item;
  quantity: number;
  lineTotal: number;
}

export interface CartSummary {
  lines: PricedCartLine[];
  /** Cart lines whose item is no longer in the catalog. */
  missing: string[];
  units: number;
  subtotal: number;
}

/** Prices the cart from catalog data. The server recomputes the real total from the database. */
export function summarizeCart(cart: CartLine[], itemsById: ReadonlyMap<string, Item>): CartSummary {
  const lines: PricedCartLine[] = [];
  const missing: string[] = [];
  let cents = 0;
  let units = 0;
  for (const line of cart) {
    const item = itemsById.get(line.itemId);
    if (!item) {
      missing.push(line.itemId);
      continue;
    }
    const lineCents = toCents(item.price) * line.quantity;
    cents += lineCents;
    units += line.quantity;
    lines.push({ item, quantity: line.quantity, lineTotal: lineCents / 100 });
  }
  return { lines, missing, units, subtotal: cents / 100 };
}

export interface CartProblems {
  /** Lines whose item is no longer listed. */
  missing: string[];
  /** Lines asking for more than the item's current maximum (stock changed). */
  overStock: { item: Item; quantity: number; max: number }[];
}

/** What must be fixed before the bag can be ordered. Used by the cart and checkout pages alike. */
export function cartProblems(cart: CartLine[], itemsById: ReadonlyMap<string, Item>): CartProblems {
  const missing: string[] = [];
  const overStock: CartProblems['overStock'] = [];
  for (const line of cart) {
    const item = itemsById.get(line.itemId);
    if (!item) missing.push(line.itemId);
    else if (line.quantity > maxQuantity(item)) overStock.push({ item, quantity: line.quantity, max: maxQuantity(item) });
  }
  return { missing, overStock };
}

export function hasProblems(problems: CartProblems): boolean {
  return problems.missing.length > 0 || problems.overStock.length > 0;
}
