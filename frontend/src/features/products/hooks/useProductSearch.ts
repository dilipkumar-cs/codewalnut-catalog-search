import { useEffect, useState } from 'react';
import { isAbortError } from '@/lib/http';
import { searchProducts } from '../api/productApi';
import type { PagedResponse, Product, ProductSearchParams } from '../types';

export type ProductSearchState =
  | { status: 'loading'; data: PagedResponse<Product> | null }
  | { status: 'success'; data: PagedResponse<Product> }
  | { status: 'error'; data: PagedResponse<Product> | null; message: string };

/**
 * Runs a product search whenever the parameters change. Only the latest request can update
 * state: each run aborts the previous request in its cleanup and ignores a response whose
 * signal was already aborted. A slow, stale response therefore cannot overwrite newer results
 * or clear the loading flag. The previous page stays visible while loading, to avoid flicker.
 */
export function useProductSearch({ q, category, page, size }: ProductSearchParams): ProductSearchState {
  const [state, setState] = useState<ProductSearchState>({ status: 'loading', data: null });

  useEffect(() => {
    const controller = new AbortController();
    setState((prev) => ({ status: 'loading', data: prev.data }));

    searchProducts({ q, category, page, size }, controller.signal)
      .then((data) => {
        if (!controller.signal.aborted) setState({ status: 'success', data });
      })
      .catch((error: unknown) => {
        if (controller.signal.aborted || isAbortError(error)) return;
        const message = error instanceof Error ? error.message : 'Search failed.';
        setState((prev) => ({ status: 'error', data: prev.data, message }));
      });

    return () => controller.abort();
  }, [q, category, page, size]);

  return state;
}
