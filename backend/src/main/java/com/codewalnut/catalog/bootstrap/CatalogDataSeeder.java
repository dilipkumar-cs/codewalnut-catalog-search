package com.codewalnut.catalog.bootstrap;

import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.repository.ProductRepository;
import java.util.List;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.BulkOperations.BulkMode;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

/**
 * Loads the spec's seed (7 fixtures + 50,000 generated rows = 50,007 documents) into an empty
 * collection. It never touches a collection that already has data, so a restart is cheap and
 * cannot overwrite changes. Runs after {@link com.codewalnut.catalog.config.MongoIndexConfig}.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
@ConditionalOnBooleanProperty(name = "catalog.seed.enabled", matchIfMissing = true)
public class CatalogDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogDataSeeder.class);

    static final int GENERATED_ITEMS = 50_000;
    private static final int BATCH_SIZE = 5_000;

    private final ProductRepository productRepository;
    private final MongoTemplate mongoTemplate;

    public CatalogDataSeeder(ProductRepository productRepository, MongoTemplate mongoTemplate) {
        this.productRepository = productRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        long existing = productRepository.count();
        if (existing > 0) {
            log.info("Skipping seed: '{}' already holds {} documents", Product.COLLECTION, existing);
            return;
        }
        List<Product> products = Stream.concat(
                        CatalogFixtures.EXPLICIT.stream(),
                        CatalogFixtures.generated(GENERATED_ITEMS).stream())
                .toList();

        long started = System.nanoTime();
        for (int from = 0; from < products.size(); from += BATCH_SIZE) {
            List<Product> batch = products.subList(from, Math.min(from + BATCH_SIZE, products.size()));
            mongoTemplate.bulkOps(BulkMode.UNORDERED, Product.class).insert(batch).execute();
        }
        log.info("Seeded {} products in {} ms", products.size(), (System.nanoTime() - started) / 1_000_000);
    }
}
