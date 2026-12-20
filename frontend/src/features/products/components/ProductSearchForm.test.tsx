import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { ProductSearchForm } from './ProductSearchForm';

const renderForm = (overrides: Partial<Parameters<typeof ProductSearchForm>[0]> = {}) => {
  const props = {
    query: '',
    category: '' as const,
    onQueryChange: vi.fn(),
    onCategoryChange: vi.fn(),
    ...overrides,
  };
  render(<ProductSearchForm {...props} />);
  return props;
};

describe('ProductSearchForm', () => {
  it('has labeled controls', () => {
    renderForm();

    expect(screen.getByRole('searchbox', { name: 'Product name starts with' })).toBeInTheDocument();
    expect(screen.getByRole('combobox', { name: 'Category' })).toBeInTheDocument();
  });

  it('limits the query to 80 characters', () => {
    renderForm();

    expect(screen.getByLabelText('Product name starts with')).toHaveAttribute('maxLength', '80');
  });

  it('reports typed text and the selected category', async () => {
    const user = userEvent.setup();
    const props = renderForm();

    await user.type(screen.getByLabelText('Product name starts with'), 'a');
    await user.selectOptions(screen.getByLabelText('Category'), 'ELECTRONICS');

    expect(props.onQueryChange).toHaveBeenCalledWith('a');
    expect(props.onCategoryChange).toHaveBeenCalledWith('ELECTRONICS');
  });

  it('offers all categories plus an "All categories" option', () => {
    renderForm();

    const options = screen.getAllByRole('option').map((o) => o.textContent);
    expect(options).toEqual(['All categories', 'Tools', 'Office', 'Electronics']);
  });

  it('does not reload the page when Enter is pressed', async () => {
    const user = userEvent.setup();
    renderForm();

    await user.type(screen.getByLabelText('Product name starts with'), '{Enter}');

    expect(screen.getByRole('search')).toBeInTheDocument();
  });
});
