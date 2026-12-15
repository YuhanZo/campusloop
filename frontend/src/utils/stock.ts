export type StockStatus = 'out' | 'last' | 'low' | 'in';

/** "Only 1 left" matters on a second-hand site, where most items are one of a kind. */
export function stockStatus(availableQuantity: number): StockStatus {
  if (availableQuantity <= 0) return 'out';
  if (availableQuantity === 1) return 'last';
  if (availableQuantity <= 3) return 'low';
  return 'in';
}

export function stockLabel(availableQuantity: number): string {
  switch (stockStatus(availableQuantity)) {
    case 'out':
      return 'Sold out';
    case 'last':
      return 'Only 1 left';
    case 'low':
      return `Only ${availableQuantity} left`;
    default:
      return `${availableQuantity} in stock`;
  }
}
