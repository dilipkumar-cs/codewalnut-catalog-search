import type { PagedResponse, Product } from '@/features/products/types';

export const buildProduct = (overrides: Partial<Product> = {}): Product => ({
  id: 'FIX-001',
  name: 'Alpha Drill',
  category: 'TOOLS',
  priceCents: 10000,
  ...overrides,
});

export const buildPage = <T>(items: T[], overrides: Partial<PagedResponse<T>> = {}): PagedResponse<T> => ({
  items,
  page: 0,
  size: 20,
  total: items.length,
  totalPages: items.length === 0 ? 0 : 1,
  ...overrides,
});

export const jsonResponse = (body: unknown, status = 200, contentType = 'application/json') =>
  new Response(JSON.stringify(body), { status, headers: { 'Content-Type': contentType } });

/** A response the test resolves by hand, to simulate slow or out-of-order replies. */
export function deferredResponse() {
  let resolve!: (response: Response) => void;
  const promise = new Promise<Response>((r) => (resolve = r));
  return { promise, resolve };
}
