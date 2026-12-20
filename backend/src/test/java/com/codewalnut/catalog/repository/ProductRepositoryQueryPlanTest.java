package com.codewalnut.catalog.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.codewalnut.catalog.bootstrap.CatalogFixtures;
import com.codewalnut.catalog.config.MongoIndexConfig;
import com.codewalnut.catalog.dto.request.ProductSearchRequest;
import com.codewalnut.catalog.mapper.ProductMapper;
import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.model.ProductSearchCriteria;
import com.codewalnut.catalog.support.MongoIntegrationTest;
import java.util.Optional;
import org.bson.Document;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

/**
 * A8: on the full 50,007-document seed, search is answered by an index scan with no in-memory
 * SORT. MongoDB reads about {@code limit} keys, not the whole collection.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProductRepositoryQueryPlanTest extends MongoIntegrationTest {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private MongoIndexConfig mongoIndexConfig;

    @Autowired
    private ProductRepository productRepository;

    private final ProductMapper mapper = new ProductMapper();

    @BeforeAll
    void loadFullSeed() {
        mongoTemplate.dropCollection(Product.class);
        mongoIndexConfig.ensureIndexes();
        mongoTemplate.insertAll(CatalogFixtures.EXPLICIT);
        mongoTemplate.insertAll(CatalogFixtures.generated(50_000));
        assertThat(mongoTemplate.estimatedCount(Product.class)).isEqualTo(50_007);
    }

    @ParameterizedTest(name = "q=''{0}'', category=''{1}'' uses {2}")
    @CsvSource({
        "'',      '',     active_nameKey_id",
        "item,    '',     active_nameKey_id",
        "'',      TOOLS,  active_category_nameKey_id",
        "alpha,   TOOLS,  active_category_nameKey_id"
    })
    void usesIndexScanWithoutBlockingSort(String q, String category, String expectedIndex) {
        ProductSearchCriteria criteria = mapper.toCriteria(new ProductSearchRequest(q, category, 0, 20));
        Query query = new Query(ProductRepositoryCustomImpl.buildFilter(criteria))
                .with(ProductRepositoryCustomImpl.SEARCH_ORDER)
                .limit(criteria.size());

        Document explain = explain(query);
        String winningPlan = winningPlan(explain).toJson();
        Document stats = explain.get("executionStats", Document.class);

        assertThat(winningPlan).contains("IXSCAN").contains(expectedIndex);
        assertThat(winningPlan).doesNotContain("\"SORT\"").doesNotContain("COLLSCAN");
        assertThat(stats.getInteger("totalDocsExamined")).isLessThanOrEqualTo(criteria.size());
        assertThat(stats.getInteger("totalKeysExamined")).isLessThanOrEqualTo(criteria.size() + 1);
    }

    @Test
    void searchReturnsExactTotalOnFullSeed() {
        // 7 fixtures (6 active) + 50,000 generated (2,500 inactive) = 47,506 active.
        var page = productRepository.search(mapper.toCriteria(new ProductSearchRequest(null, null, 0, 20)));

        assertThat(page.getTotalElements()).isEqualTo(47_506);
        assertThat(page.getContent()).hasSize(20);
    }

    private Document explain(Query query) {
        Document find = new Document("find", Product.COLLECTION)
                .append("filter", query.getQueryObject())
                .append("sort", query.getSortObject())
                .append("limit", query.getLimit());
        return mongoTemplate.executeCommand(new Document("explain", find).append("verbosity", "executionStats"));
    }

    private static Document winningPlan(Document explain) {
        Document plan = explain.get("queryPlanner", Document.class).get("winningPlan", Document.class);
        // MongoDB 7 with the slot-based engine nests the classic plan under "queryPlan".
        return Optional.ofNullable(plan.get("queryPlan", Document.class)).orElse(plan);
    }
}
