interface PaginationProps {
  /** Zero-based current page. */
  page: number;
  totalPages: number;
  disabled?: boolean;
  onPageChange: (page: number) => void;
}

/** Previous/Next pagination for zero-based, server-side pages. */
export function Pagination({ page, totalPages, disabled = false, onPageChange }: PaginationProps) {
  const hasPrevious = page > 0;
  const hasNext = page + 1 < totalPages;

  return (
    <nav aria-label="Pagination" className="d-flex align-items-center justify-content-between gap-2">
      <button
        type="button"
        className="btn btn-outline-primary"
        disabled={disabled || !hasPrevious}
        onClick={() => onPageChange(page - 1)}
      >
        Previous
      </button>
      <span className="text-body-secondary" aria-current="page">
        Page {totalPages === 0 ? 0 : page + 1} of {totalPages}
      </span>
      <button
        type="button"
        className="btn btn-outline-primary"
        disabled={disabled || !hasNext}
        onClick={() => onPageChange(page + 1)}
      >
        Next
      </button>
    </nav>
  );
}
