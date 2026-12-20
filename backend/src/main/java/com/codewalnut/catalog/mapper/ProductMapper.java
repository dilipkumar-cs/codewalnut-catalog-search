package com.codewalnut.catalog.mapper;

import com.codewalnut.catalog.dto.request.ProductSearchRequest;
import com.codewalnut.catalog.dto.response.ProductResponse;
import com.codewalnut.catalog.model.Category;
import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.model.ProductSearchCriteria;
import com.codewalnut.catalog.util.TextNormalizer;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Maps between API DTOs and the domain model. */
@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(product.id(), product.name(), product.category(), product.priceCents());
    }

    /** Expects a request that has already passed Bean Validation. */
    public ProductSearchCriteria toCriteria(ProductSearchRequest request) {
        Optional<Category> category = request.category().isEmpty()
                ? Optional.empty()
                : Optional.of(Category.valueOf(request.category()));
        return new ProductSearchCriteria(
                TextNormalizer.normalize(request.q()), category, request.page(), request.size());
    }
}
