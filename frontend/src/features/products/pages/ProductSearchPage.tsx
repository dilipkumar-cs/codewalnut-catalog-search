import { useRef, useState } from 'react';
import { Pagination } from '@/components/Pagination';
import { useDebouncedValue } from '@/hooks/useDebouncedValue';
import { ProductSearchForm } from '../components/ProductSearchForm';
import { ProductTable } from '../components/ProductTable';
import { PAGE_SIZE, SEARCH_DEBOUNCE_MS } from '../constants';
import { useProductSearch } from '../hooks/useProductSearch';
import type { CategoryFilter } from '../types';
import styles from './ProductSearchPage.module.css';

const prefersReducedMotion = () => window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false;

const formatCount = (total: number) => `${total.toLocaleString('en-US')} ${total === 1 ? 'product' : 'products'} found`;

export function ProductSearchPage() {
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState<CategoryFilter>('');
  const debouncedQuery = useDebouncedValue(query.trim(), SEARCH_DEBOUNCE_MS);

  // The page belongs to one (query, category) pair. When the filters change, the page falls
  // back to 0 in the same render, so no request is ever sent for the new filters with the old page.
  const filterKey = `${debouncedQuery}\u0000${category}`;
  const [pageState, setPageState] = useState({ filterKey, page: 0 });
  const page = pageState.filterKey === filterKey ? pageState.page : 0;
  const resultsHeadingRef = useRef<HTMLHeadingElement>(null);

  const goToPage = (next: number) => {
    setPageState({ filterKey, page: next });
    // Pagination sits below the table, so return the user to the top, where the new page
    // starts. Focus moves to the results heading, so keyboard and screen-reader users land
    // on the new page too, not on a button at the bottom.
    window.scrollTo({ top: 0, behavior: prefersReducedMotion() ? 'auto' : 'smooth' });
    resultsHeadingRef.current?.focus({ preventScroll: true });
  };

  const search = useProductSearch({ q: debouncedQuery, category, page, size: PAGE_SIZE });
  const isLoading = search.status === 'loading';
  // Hide earlier results when an error shows, so stale rows are not mistaken for an answer.
  const data = search.status === 'error' ? null : search.data;

  return (
    <main className={`container py-4 ${styles.page}`}>
      <h1 className="h3 mb-4">Product search</h1>

      <ProductSearchForm query={query} category={category} onQueryChange={setQuery} onCategoryChange={setCategory} />

      <section className="mt-4" aria-labelledby="results-heading" aria-busy={isLoading}>
        <div className={`d-flex align-items-center gap-2 mb-2 ${styles.resultsHeader}`}>
          <h2
            id="results-heading"
            ref={resultsHeadingRef}
            tabIndex={-1}
            className={`h6 mb-0 ${styles.resultsHeading}`}
            aria-live="polite"
          >
            {data ? formatCount(data.total) : 'Results'}
          </h2>
          {isLoading && (
            <div className="spinner-border spinner-border-sm text-primary" role="status">
              <span className="visually-hidden">Loading…</span>
            </div>
          )}
        </div>

        {search.status === 'error' && (
          <div className="alert alert-danger" role="alert">
            {search.message}
          </div>
        )}

        {data && data.items.length > 0 && (
          <>
            <ProductTable products={data.items} />
            <div className="mt-3">
              <Pagination page={page} totalPages={data.totalPages} disabled={isLoading} onPageChange={goToPage} />
            </div>
          </>
        )}

        {data && data.items.length === 0 && search.status === 'success' && (
          <p className="text-body-secondary">
            {data.total === 0 ? 'No products match your search.' : 'This page is empty.'}
          </p>
        )}
      </section>
    </main>
  );
}
