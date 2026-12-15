/** An item as returned by GET /api/inventory/items (specs/api.md). */
export interface Item {
  id: string;
  name: string;
  description: string;
  condition: Condition;
  price: number;
  availableQuantity: number;
  imageUrl: string | null;
  category: { id: string; name: string };
  seller: Seller;
}

export type Condition = 'New' | 'Like New' | 'Good' | 'Fair';

export interface Seller {
  id: number;
  displayName: string;
  major: string;
  classYear: string;
}

export interface CartLine {
  itemId: string;
  quantity: number;
}

export interface Customer {
  name: string;
  email: string;
}

export interface Shipping {
  recipientName: string;
  addressLine1: string;
  addressLine2: string;
  city: string;
  state: string;
  zip: string;
}

/** Kept in memory only and sent once with the order; never stored by the browser. */
export interface Payment {
  cardHolderName: string;
  cardNumber: string;
  expirationDate: string;
  cvv: string;
}

export interface ConfirmationLine {
  itemId: string;
  name: string;
  unitPrice: number;
  quantity: number;
  lineTotal: number;
}

export interface Confirmation {
  confirmationNumber: string;
  total: number;
  lines: ConfirmationLine[];
}

export interface Shortage {
  itemId: string;
  requested: number;
  available: number;
}
