/** These mirror the backend's validation rules (ProductSearchRequest). */
export const CATEGORIES = ['TOOLS', 'OFFICE', 'ELECTRONICS'] as const;

export const CATEGORY_LABELS = {
  TOOLS: 'Tools',
  OFFICE: 'Office',
  ELECTRONICS: 'Electronics',
} as const satisfies Record<(typeof CATEGORIES)[number], string>;

export const MAX_QUERY_LENGTH = 80;
export const PAGE_SIZE = 20;
export const SEARCH_DEBOUNCE_MS = 300;
