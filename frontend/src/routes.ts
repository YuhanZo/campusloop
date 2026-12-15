export const PATHS = {
  home: '/',
  shop: '/shop',
  item: '/items/:itemId',
  cart: '/cart',
  checkout: '/checkout',
  confirmation: '/order/confirmed',
  about: '/about',
  contact: '/contact',
} as const;

export function itemPath(itemId: string): string {
  return `/items/${encodeURIComponent(itemId)}`;
}

export function shopPath(options: { q?: string; category?: string } = {}): string {
  const params = new URLSearchParams();
  if (options.q) params.set('q', options.q);
  if (options.category) params.set('category', options.category);
  const query = params.toString();
  return query ? `${PATHS.shop}?${query}` : PATHS.shop;
}
