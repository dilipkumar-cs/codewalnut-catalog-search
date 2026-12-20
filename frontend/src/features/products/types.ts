import type { CATEGORIES } from './constants';

export type Category = (typeof CATEGORIES)[number];

/** The category filter value: one category, or '' for all categories. */
export type CategoryFilter = Category | '';

export interface Product {
  id: string;
  name: string;
  category: Category;
  priceCents: number;
}

export interface PagedResponse<T> {
  items: T[];
  page: number;
  size: number;
  total: number;
  totalPages: number;
}

export interface ProductSearchParams {
  q: string;
  category: CategoryFilter;
  page: number;
  size: number;
}
