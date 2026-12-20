import { describe, expect, it } from 'vitest';
import { buildProductSearchUrl } from './productApi';

describe('buildProductSearchUrl', () => {
  it('omits blank filters', () => {
    expect(buildProductSearchUrl({ q: '  ', category: '', page: 0, size: 20 })).toBe(
      '/api/products/search?page=0&size=20',
    );
  });

  it('trims the query and includes every filter', () => {
    expect(buildProductSearchUrl({ q: ' Alpha ', category: 'TOOLS', page: 2, size: 10 })).toBe(
      '/api/products/search?q=Alpha&category=TOOLS&page=2&size=10',
    );
  });

  it('URL-encodes special characters instead of passing them raw', () => {
    expect(buildProductSearchUrl({ q: 'A+B & co', category: '', page: 0, size: 20 })).toContain('q=A%2BB+%26+co');
  });
});
