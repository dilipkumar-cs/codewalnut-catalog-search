import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi, type Mock } from 'vitest';
import { buildPage, buildProduct, deferredResponse, jsonResponse } from '@/test/factories';
import { ProductSearchPage } from './ProductSearchPage';

let fetchMock: Mock<typeof fetch>;

const requestedUrls = () => fetchMock.mock.calls.map(([url]) => new URL(String(url), 'http://localhost'));
const lastParams = () => requestedUrls().at(-1)!.searchParams;
const queryInput = () => screen.getByLabelText('Product name starts with');

beforeEach(() => {
  fetchMock = vi.fn<typeof fetch>();
  vi.stubGlobal('fetch', fetchMock);
});

describe('ProductSearchPage', () => {
  it('loads the first page and shows prices in USD', async () => {
    fetchMock.mockResolvedValue(jsonResponse(buildPage([buildProduct()])));

    render(<ProductSearchPage />);

    expect(await screen.findByText('Alpha Drill')).toBeInTheDocument();
    expect(screen.getByText('$100.00')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: '1 product found' })).toBeInTheDocument();
    expect(lastParams().get('page')).toBe('0');
    expect(lastParams().get('size')).toBe('20');
  });

  it('debounces typing into a single request for the final query', async () => {
    fetchMock.mockImplementation(async () => jsonResponse(buildPage([buildProduct()])));
    const user = userEvent.setup();
    render(<ProductSearchPage />);
    await screen.findByText('Alpha Drill');
    fetchMock.mockClear();

    await user.type(queryInput(), 'alpha');

    await waitFor(() => expect(fetchMock).toHaveBeenCalledTimes(1));
    expect(lastParams().get('q')).toBe('alpha');
  });

  it('keeps the newest results when an older response arrives late', async () => {
    const slow = deferredResponse();
    const fast = deferredResponse();
    fetchMock
      .mockResolvedValueOnce(jsonResponse(buildPage([buildProduct({ id: 'INIT', name: 'Initial' })])))
      .mockReturnValueOnce(slow.promise)
      .mockReturnValueOnce(fast.promise);
    const user = userEvent.setup();
    render(<ProductSearchPage />);
    await screen.findByText('Initial');

    await user.type(queryInput(), 'al');
    await waitFor(() => expect(fetchMock).toHaveBeenCalledTimes(2));
    await user.type(queryInput(), 'pha');
    await waitFor(() => expect(fetchMock).toHaveBeenCalledTimes(3));

    fast.resolve(jsonResponse(buildPage([buildProduct({ id: 'NEW', name: 'Alpha Newest' })])));
    expect(await screen.findByText('Alpha Newest')).toBeInTheDocument();

    slow.resolve(jsonResponse(buildPage([buildProduct({ id: 'OLD', name: 'Stale Result' })])));
    await new Promise((r) => setTimeout(r, 50));
    expect(screen.queryByText('Stale Result')).not.toBeInTheDocument();
    expect(screen.getByText('Alpha Newest')).toBeInTheDocument();
    expect(screen.queryByRole('status')).not.toBeInTheDocument();
  });

  it('pages with Next and resets to page 0 when the category changes', async () => {
    fetchMock.mockImplementation(async (url) => {
      const page = Number(new URL(String(url), 'http://localhost').searchParams.get('page'));
      return jsonResponse(
        buildPage([buildProduct({ id: `P${page}`, name: `Product on page ${page}` })], {
          page,
          total: 60,
          totalPages: 3,
        }),
      );
    });
    const user = userEvent.setup();
    render(<ProductSearchPage />);
    await screen.findByText('Product on page 0');

    await user.click(screen.getByRole('button', { name: 'Next' }));
    expect(await screen.findByText('Product on page 1')).toBeInTheDocument();
    expect(screen.getByText('Page 2 of 3')).toBeInTheDocument();

    await user.selectOptions(screen.getByLabelText('Category'), 'OFFICE');
    await waitFor(() => expect(lastParams().get('category')).toBe('OFFICE'));
    expect(lastParams().get('page')).toBe('0');
    const sentOldPageWithNewFilter = requestedUrls().some(
      (u) => u.searchParams.get('category') === 'OFFICE' && u.searchParams.get('page') !== '0',
    );
    expect(sentOldPageWithNewFilter).toBe(false);
  });

  it('scrolls to the top and focuses the results heading after changing page', async () => {
    fetchMock.mockImplementation(async () => jsonResponse(buildPage([buildProduct()], { total: 60, totalPages: 3 })));
    const user = userEvent.setup();
    render(<ProductSearchPage />);
    await screen.findByText('Alpha Drill');
    expect(window.scrollTo).not.toHaveBeenCalled();

    await user.click(screen.getByRole('button', { name: 'Next' }));

    expect(window.scrollTo).toHaveBeenCalledWith(expect.objectContaining({ top: 0 }));
    expect(screen.getByRole('heading', { level: 2 })).toHaveFocus();
  });

  it('shows an empty state when nothing matches', async () => {
    fetchMock.mockResolvedValue(jsonResponse(buildPage([])));

    render(<ProductSearchPage />);

    expect(await screen.findByText('No products match your search.')).toBeInTheDocument();
    expect(screen.queryByRole('table')).not.toBeInTheDocument();
  });

  it('shows API failures visibly', async () => {
    fetchMock.mockResolvedValue(jsonResponse({ status: 500, detail: 'An unexpected error occurred.' }, 500));

    render(<ProductSearchPage />);

    const alert = await screen.findByRole('alert');
    expect(within(alert).getByText('An unexpected error occurred.')).toBeInTheDocument();
  });
});
