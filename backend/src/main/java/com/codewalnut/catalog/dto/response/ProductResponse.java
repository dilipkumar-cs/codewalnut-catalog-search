package com.codewalnut.catalog.dto.response;

import com.codewalnut.catalog.model.Category;

/** Public view of a product: the only fields the search API exposes. */
public record ProductResponse(String id, String name, Category category, long priceCents) {
}
