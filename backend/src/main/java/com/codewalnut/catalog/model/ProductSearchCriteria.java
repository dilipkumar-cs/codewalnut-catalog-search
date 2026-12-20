package com.codewalnut.catalog.model;

import java.util.Optional;

/**
 * A normalized search query, handed from the service layer to the repository. It is built from
 * an already validated request by {@link com.codewalnut.catalog.mapper.ProductMapper}.
 *
 * @param prefix lowercase name prefix; empty matches every active product
 * @param category exact category filter, or empty for all categories
 * @param page zero-based page index
 * @param size page size
 */
public record ProductSearchCriteria(String prefix, Optional<Category> category, int page, int size) {

    /** Number of documents to skip. Validation caps it at 1000 * 100, so no overflow is possible. */
    public long offset() {
        return (long) page * size;
    }
}
