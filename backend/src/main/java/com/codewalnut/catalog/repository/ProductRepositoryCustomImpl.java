package com.codewalnut.catalog.repository;

import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.model.ProductSearchCriteria;
import com.codewalnut.catalog.util.PrefixRange;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

/** Spring Data picks this up as the implementation of {@link ProductRepositoryCustom}. */
class ProductRepositoryCustomImpl implements ProductRepositoryCustom {

    /** nameKey, then _id as a unique tie-breaker, so page boundaries are deterministic. */
    static final Sort SEARCH_ORDER = Sort.by(
            Sort.Order.asc(Product.Fields.NAME_KEY),
            Sort.Order.asc(Product.Fields.ID));

    private final MongoTemplate mongoTemplate;

    ProductRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Page<Product> search(ProductSearchCriteria criteria) {
        PageRequest pageable = PageRequest.of(criteria.page(), criteria.size(), SEARCH_ORDER);
        Criteria filter = buildFilter(criteria);

        long total = mongoTemplate.count(new Query(filter), Product.class);
        // A page past the end (or no matches at all) is valid and returns empty content with
        // the real total, so skip the second round trip.
        if (pageable.getOffset() >= total) {
            return new PageImpl<>(List.of(), pageable, total);
        }
        List<Product> content = mongoTemplate.find(new Query(filter).with(pageable), Product.class);
        return new PageImpl<>(content, pageable, total);
    }

    /** {@code active = true AND [category = ?] AND [prefix <= nameKey < upperBound]}. */
    static Criteria buildFilter(ProductSearchCriteria criteria) {
        Criteria filter = Criteria.where(Product.Fields.ACTIVE).is(true);
        criteria.category().ifPresent(category ->
                filter.and(Product.Fields.CATEGORY).is(category.name()));

        String prefix = criteria.prefix();
        if (!prefix.isEmpty()) {
            Criteria nameKey = filter.and(Product.Fields.NAME_KEY).gte(prefix);
            PrefixRange.upperBoundExclusive(prefix).ifPresent(nameKey::lt);
        }
        return filter;
    }
}
