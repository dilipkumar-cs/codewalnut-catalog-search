package com.codewalnut.catalog.config;

import static org.springframework.data.domain.Sort.Direction.ASC;

import com.codewalnut.catalog.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;

/**
 * Creates the indexes that back the two search query shapes. Both follow the equality, sort,
 * range rule and end in {@code nameKey, _id}, so MongoDB returns results already sorted with no
 * in-memory SORT stage:
 *
 * <ul>
 *   <li>{@code {active, nameKey, _id}}: no category filter.
 *   <li>{@code {active, category, nameKey, _id}}: category filter.
 * </ul>
 *
 * <p>Indexes are created explicitly here, not through {@code auto-index-creation}, so they are
 * visible and reviewable. Creating an index that already exists does nothing, so this is safe
 * on every start.
 */
@Configuration(proxyBeanMethods = false)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MongoIndexConfig implements ApplicationRunner {

    public static final String ACTIVE_NAME_INDEX = "active_nameKey_id";
    public static final String ACTIVE_CATEGORY_NAME_INDEX = "active_category_nameKey_id";

    private static final Logger log = LoggerFactory.getLogger(MongoIndexConfig.class);

    private final MongoTemplate mongoTemplate;

    public MongoIndexConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        ensureIndexes();
    }

    public void ensureIndexes() {
        IndexOperations indexOps = mongoTemplate.indexOps(Product.class);
        indexOps.createIndex(new Index()
                .on(Product.Fields.ACTIVE, ASC)
                .on(Product.Fields.NAME_KEY, ASC)
                .on(Product.Fields.ID, ASC)
                .named(ACTIVE_NAME_INDEX));
        indexOps.createIndex(new Index()
                .on(Product.Fields.ACTIVE, ASC)
                .on(Product.Fields.CATEGORY, ASC)
                .on(Product.Fields.NAME_KEY, ASC)
                .on(Product.Fields.ID, ASC)
                .named(ACTIVE_CATEGORY_NAME_INDEX));
        log.info("Product search indexes are in place");
    }
}
