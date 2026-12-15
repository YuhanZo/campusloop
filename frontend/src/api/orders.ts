import type { CartLine, Confirmation, Customer, Payment, Shipping, Shortage } from '../models/types';
import { cardNumberDigits } from '../utils/cardNumber';
import { ApiError, apiFetch } from './client';

export interface OrderInput {
  customer: Customer;
  items: CartLine[];
  shipping: Shipping;
  payment: Payment;
}

/** Every outcome of POST /api/orders, so the UI can react to each one (specs/api.md). */
export type OrderResult =
  | { kind: 'confirmed'; confirmation: Confirmation }
  | { kind: 'invalid'; fieldErrors: Record<string, string>; message: string }
  | { kind: 'insufficientStock'; shortages: Shortage[] }
  | { kind: 'itemNotFound'; message: string }
  | { kind: 'unavailable'; message: string };

const TRY_AGAIN = 'We could not place your order. Please try again in a moment.';

interface ErrorBody {
  error?: unknown;
  message?: unknown;
  details?: unknown;
}

function errorBody(body: unknown): ErrorBody {
  return typeof body === 'object' && body !== null ? (body as ErrorBody) : {};
}

function isShortage(value: unknown): value is Shortage {
  if (typeof value !== 'object' || value === null) return false;
  const s = value as Record<string, unknown>;
  return typeof s.itemId === 'string' && typeof s.requested === 'number' && typeof s.available === 'number';
}

/** The request body: card number digits only, blank optional address line sent as null. */
export function toRequestBody(order: OrderInput) {
  return {
    customer: { name: order.customer.name.trim(), email: order.customer.email.trim() },
    items: order.items.map((line) => ({ itemId: line.itemId, quantity: line.quantity })),
    shipping: {
      ...order.shipping,
      recipientName: order.shipping.recipientName.trim(),
      addressLine1: order.shipping.addressLine1.trim(),
      addressLine2: order.shipping.addressLine2.trim() || null,
      city: order.shipping.city.trim(),
      state: order.shipping.state.trim().toUpperCase(),
      zip: order.shipping.zip.trim(),
    },
    payment: {
      cardHolderName: order.payment.cardHolderName.trim(),
      cardNumber: cardNumberDigits(order.payment.cardNumber),
      expirationDate: order.payment.expirationDate.trim(),
      cvv: order.payment.cvv.trim(),
    },
  };
}

/** Maps a failed call to an outcome the UI understands. */
export function toOrderResult(error: ApiError): OrderResult {
  const body = errorBody(error.body);
  const message = typeof body.message === 'string' && body.message ? body.message : TRY_AGAIN;
  const details = typeof body.details === 'object' && body.details !== null ? (body.details as Record<string, unknown>) : {};

  if (error.status === 400) {
    const fieldErrors: Record<string, string> = {};
    for (const [field, text] of Object.entries(details)) {
      if (typeof text === 'string') fieldErrors[field] = text;
    }
    return { kind: 'invalid', fieldErrors, message };
  }
  if (error.status === 409 && Array.isArray(details.shortages)) {
    return { kind: 'insufficientStock', shortages: details.shortages.filter(isShortage) };
  }
  if (error.status === 404 && body.error === 'ITEM_NOT_FOUND') {
    return { kind: 'itemNotFound', message: 'An item in your bag is no longer listed. Please remove it and try again.' };
  }
  if (error.status === 0) {
    return { kind: 'unavailable', message: 'We could not reach CampusLoop. Check your connection and try again.' };
  }
  return { kind: 'unavailable', message: TRY_AGAIN };
}

/** Places an order; never throws for HTTP or network failures. */
export async function placeOrder(order: OrderInput): Promise<OrderResult> {
  try {
    const confirmation = await apiFetch<Confirmation>('/api/orders', {
      method: 'POST',
      body: JSON.stringify(toRequestBody(order)),
    });
    return { kind: 'confirmed', confirmation };
  } catch (error) {
    if (error instanceof ApiError) return toOrderResult(error);
    throw error;
  }
}
