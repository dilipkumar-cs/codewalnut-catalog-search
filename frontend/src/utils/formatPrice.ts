const usd = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });

/** Formats integer cents as US dollars, e.g. 10000 -> "$100.00". */
export function formatPriceCents(cents: number): string {
  return usd.format(cents / 100);
}
