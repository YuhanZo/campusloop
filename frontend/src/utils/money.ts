const USD = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });

export function formatMoney(amount: number): string {
  return USD.format(amount);
}

/** Integer cents, so sums never pick up floating-point error. */
export function toCents(amount: number): number {
  return Math.round(amount * 100);
}
