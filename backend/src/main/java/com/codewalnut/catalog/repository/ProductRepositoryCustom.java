package com.codewalnut.catalog.repository;

import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.model.ProductSearchCriteria;
import org.springframework.data.domain.Page;

public interface ProductRepositoryCustom {

    /**
     * Returns one page of active products that match the criteria, sorted by {@code nameKey}
     * then {@code _id}. Filtering, sorting, paging and counting all run in MongoDB.
     */
    Page<Product> search(ProductSearchCriteria criteria);
}
