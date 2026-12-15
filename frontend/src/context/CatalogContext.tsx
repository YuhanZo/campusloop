import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { getItems } from '../api/inventory';
import type { Item } from '../models/types';

export type CatalogStatus = 'loading' | 'ready' | 'error';

interface CatalogValue {
  items: Item[];
  itemsById: ReadonlyMap<string, Item>;
  status: CatalogStatus;
  /** Reloads stock and prices, e.g. after an order. */
  refresh: () => void;
}

const CatalogContext = createContext<CatalogValue | null>(null);

/** Shares the full catalog from the inventory API. Adapted from the Lab 7 ProductsContext. */
export function CatalogProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<Item[]>([]);
  const [status, setStatus] = useState<CatalogStatus>('loading');
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    let ignore = false; // drop a response that arrives after a newer request started
    getItems()
      .then((list) => {
        if (ignore) return;
        setItems(list);
        setStatus('ready');
      })
      .catch((error: unknown) => {
        if (ignore) return;
        console.error('Failed to load the catalog', error);
        setStatus((previous) => (previous === 'ready' ? 'ready' : 'error'));
      });
    return () => {
      ignore = true;
    };
  }, [attempt]);

  const refresh = useCallback(() => setAttempt((n) => n + 1), []);
  const itemsById = useMemo(() => new Map(items.map((item) => [item.id, item])), [items]);
  const value = useMemo(() => ({ items, itemsById, status, refresh }), [items, itemsById, status, refresh]);

  return <CatalogContext.Provider value={value}>{children}</CatalogContext.Provider>;
}

export function useCatalog(): CatalogValue {
  const value = useContext(CatalogContext);
  if (!value) throw new Error('useCatalog must be used inside CatalogProvider');
  return value;
}
