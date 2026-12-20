import { getJson } from '@/lib/http';
import type { PagedResponse, Product, ProductSearchParams } from '../types';

export const PRODUCT_SEARCH_ENDPOINT = '/api/products/search';

/** Builds the search URL. Blank filters are left out, so the backend defaults apply. */
export function buildProductSearchUrl({ q, category, page, size }: ProductSearchParams): string {
  const params = new URLSearchParams();
  const query = q.trim();
  if (query) params.set('q', query);
  if (category) params.set('category', category);
  params.set('page', String(page));
  params.set('size', String(size));
  return `${PRODUCT_SEARCH_ENDPOINT}?${params.toString()}`;
}

export function searchProducts(params: ProductSearchParams, signal?: AbortSignal): Promise<PagedResponse<Product>> {
  return getJson<PagedResponse<Product>>(buildProductSearchUrl(params), signal ? { signal } : {});
}
