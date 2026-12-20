package com.codewalnut.catalog.model;

import com.codewalnut.catalog.util.TextNormalizer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB document for the {@code products} collection. Never exposed by the API: controllers
 * return {@link com.codewalnut.catalog.dto.response.ProductResponse}, which omits the internal
 * {@code nameKey} and {@code active} fields.
 *
 * @param nameKey trimmed, lowercased copy of {@code name}, used for prefix matching
 * @param priceCents price in minor currency units (USD cents)
 */
@Document(collection = Product.COLLECTION)
public record Product(
        @Id String id,
        String name,
        String nameKey,
        Category category,
        long priceCents,
        boolean active) {

    public static final String COLLECTION = "products";

    /** Creates a product and derives {@code nameKey} from {@code name}, so the two never disagree. */
    public static Product create(String id, String name, Category category, long priceCents, boolean active) {
        return new Product(id, name, TextNormalizer.normalize(name), category, priceCents, active);
    }

    /** MongoDB field names, kept in one place so queries and indexes cannot drift apart. */
    public static final class Fields {
        public static final String ID = "_id";
        public static final String NAME_KEY = "nameKey";
        public static final String CATEGORY = "category";
        public static final String ACTIVE = "active";

        private Fields() {
        }
    }
}
