import type { Item } from '../models/types';
import { ApiError, apiFetch } from './client';

const ITEMS = '/api/inventory/items';

/** All items, or those whose name contains `name` (case-insensitive) when it is given. */
export function getItems(name?: string): Promise<Item[]> {
  const query = name && name.trim() ? `?name=${encodeURIComponent(name.trim())}` : '';
  return apiFetch<Item[]>(`${ITEMS}${query}`, { cache: 'no-store' });
}

/** Returns null when the item does not exist. */
export async function getItem(id: string): Promise<Item | null> {
  try {
    return await apiFetch<Item>(`${ITEMS}/${encodeURIComponent(id)}`, { cache: 'no-store' });
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) return null;
    throw error;
  }
}
