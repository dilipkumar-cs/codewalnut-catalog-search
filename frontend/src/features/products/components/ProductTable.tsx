import { formatPriceCents } from '@/utils/formatPrice';
import { CATEGORY_LABELS } from '../constants';
import type { Product } from '../types';

interface ProductTableProps {
  products: Product[];
}

export function ProductTable({ products }: ProductTableProps) {
  return (
    <div className="table-responsive">
      <table className="table table-striped table-hover align-middle mb-0">
        <caption className="visually-hidden">Matching products</caption>
        <thead>
          <tr>
            <th scope="col">Product name</th>
            <th scope="col">Category</th>
            <th scope="col" className="text-end">
              Price
            </th>
            <th scope="col" className="d-none d-sm-table-cell">
              ID
            </th>
          </tr>
        </thead>
        <tbody>
          {products.map((product) => (
            <tr key={product.id}>
              <td>{product.name}</td>
              <td>{CATEGORY_LABELS[product.category]}</td>
              <td className="text-end font-monospace">{formatPriceCents(product.priceCents)}</td>
              <td className="d-none d-sm-table-cell text-body-secondary">{product.id}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
