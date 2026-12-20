package com.codewalnut.catalog.service;

import com.codewalnut.catalog.dto.request.ProductSearchRequest;
import com.codewalnut.catalog.dto.response.PagedResponse;
import com.codewalnut.catalog.dto.response.ProductResponse;

public interface ProductService {

    /** Searches active products by name prefix and optional category, one page at a time. */
    PagedResponse<ProductResponse> searchProducts(ProductSearchRequest request);
}
