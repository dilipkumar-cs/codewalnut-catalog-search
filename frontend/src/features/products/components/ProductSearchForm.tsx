import { CATEGORIES, CATEGORY_LABELS, MAX_QUERY_LENGTH } from '../constants';
import type { CategoryFilter } from '../types';

interface ProductSearchFormProps {
  query: string;
  category: CategoryFilter;
  onQueryChange: (query: string) => void;
  onCategoryChange: (category: CategoryFilter) => void;
}

const isCategoryFilter = (value: string): value is CategoryFilter =>
  value === '' || (CATEGORIES as readonly string[]).includes(value);

export function ProductSearchForm({ query, category, onQueryChange, onCategoryChange }: ProductSearchFormProps) {
  return (
    <form className="row g-3 align-items-end" role="search" onSubmit={(e) => e.preventDefault()}>
      <div className="col-12 col-md-8">
        <label htmlFor="product-search-query" className="form-label">
          Product name starts with
        </label>
        <input
          id="product-search-query"
          type="search"
          className="form-control"
          placeholder="e.g. Alpha"
          autoComplete="off"
          maxLength={MAX_QUERY_LENGTH}
          value={query}
          onChange={(e) => onQueryChange(e.target.value)}
        />
      </div>
      <div className="col-12 col-md-4">
        <label htmlFor="product-search-category" className="form-label">
          Category
        </label>
        <select
          id="product-search-category"
          className="form-select"
          value={category}
          onChange={(e) => {
            if (isCategoryFilter(e.target.value)) onCategoryChange(e.target.value);
          }}
        >
          <option value="">All categories</option>
          {CATEGORIES.map((c) => (
            <option key={c} value={c}>
              {CATEGORY_LABELS[c]}
            </option>
          ))}
        </select>
      </div>
    </form>
  );
}
