import { createContext, useContext, useMemo, useRef, useState, type ReactNode } from 'react';
import { placeOrder, type OrderResult } from '../api/orders';
import type { CartLine, Confirmation, Customer, Item, Payment, Shipping } from '../models/types';
import { addToCart, clampQuantity } from '../utils/cart';
import { useCatalog } from './CatalogContext';

const EMPTY_CUSTOMER: Customer = { name: '', email: '' };
const EMPTY_SHIPPING: Shipping = { recipientName: '', addressLine1: '', addressLine2: '', city: '', state: '', zip: '' };
const EMPTY_PAYMENT: Payment = { cardHolderName: '', cardNumber: '', expirationDate: '', cvv: '' };

interface CheckoutValue {
  cart: CartLine[];
  customer: Customer;
  shipping: Shipping;
  payment: Payment;
  confirmation: Confirmation | null;
  placing: boolean;
  add: (item: Item, quantity: number) => void;
  setQuantity: (item: Item, quantity: number) => void;
  remove: (itemId: string) => void;
  setCustomer: (customer: Customer) => void;
  setShipping: (shipping: Shipping) => void;
  setPayment: (payment: Payment) => void;
  submit: () => Promise<OrderResult>;
}

const CheckoutContext = createContext<CheckoutValue | null>(null);

/**
 * Cart, checkout forms and the last confirmation, in memory only. Adapted from the Lab 6-7
 * CheckoutContext. Card details are cleared as soon as an order is confirmed.
 */
export function CheckoutProvider({ children }: { children: ReactNode }) {
  const { refresh } = useCatalog();
  const [cart, setCart] = useState<CartLine[]>([]);
  const [customer, setCustomer] = useState<Customer>(EMPTY_CUSTOMER);
  const [shipping, setShipping] = useState<Shipping>(EMPTY_SHIPPING);
  const [payment, setPayment] = useState<Payment>(EMPTY_PAYMENT);
  const [confirmation, setConfirmation] = useState<Confirmation | null>(null);
  const [placing, setPlacing] = useState(false);
  // A ref, not state, so a double click in the same tick cannot submit twice.
  const placingRef = useRef(false);

  const value = useMemo<CheckoutValue>(() => {
    const add = (item: Item, quantity: number) => {
      if (!placingRef.current) setCart((prev) => addToCart(prev, item, quantity));
    };
    const remove = (itemId: string) => {
      if (!placingRef.current) setCart((prev) => prev.filter((line) => line.itemId !== itemId));
    };
    const setQuantity = (item: Item, quantity: number) => {
      if (placingRef.current) return;
      const next = clampQuantity(quantity, item);
      setCart((prev) =>
        next <= 0
          ? prev.filter((line) => line.itemId !== item.id)
          : prev.map((line) => (line.itemId === item.id ? { ...line, quantity: next } : line)),
      );
    };
    const submit = async (): Promise<OrderResult> => {
      if (placingRef.current) return { kind: 'unavailable', message: 'Your order is already being placed.' };
      placingRef.current = true;
      setPlacing(true);
      try {
        const result = await placeOrder({ customer, items: cart, shipping, payment });
        if (result.kind === 'confirmed') {
          setConfirmation(result.confirmation);
          setCart([]);
          setPayment(EMPTY_PAYMENT);
        }
        if (result.kind === 'confirmed' || result.kind === 'insufficientStock' || result.kind === 'itemNotFound') {
          refresh(); // show the new stock levels and any unlisted item
        }
        return result;
      } finally {
        placingRef.current = false;
        setPlacing(false);
      }
    };
    return {
      cart, customer, shipping, payment, confirmation, placing,
      add, setQuantity, remove, setCustomer, setShipping, setPayment, submit,
    };
  }, [cart, customer, shipping, payment, confirmation, placing, refresh]);

  return <CheckoutContext.Provider value={value}>{children}</CheckoutContext.Provider>;
}

export function useCheckout(): CheckoutValue {
  const value = useContext(CheckoutContext);
  if (!value) throw new Error('useCheckout must be used inside CheckoutProvider');
  return value;
}
