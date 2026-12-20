package com.codewalnut.catalog.support;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Base class for tests that run against a real MongoDB.
 *
 * <p>By default it starts a {@code mongo:7.0} container with Testcontainers (Docker required).
 * Set {@code TEST_MONGODB_URI} (for example {@code mongodb://localhost:27017/catalog_test}) to
 * use an existing server instead. Use a dedicated database: tests drop the products
 * collection.
 *
 * <p>The container is started once and shared by every test class (singleton pattern), and
 * Spring's context cache reuses the application context.
 */
@SpringBootTest(properties = "catalog.seed.enabled=false")
public abstract class MongoIntegrationTest {

    private static final String EXTERNAL_URI = System.getenv("TEST_MONGODB_URI");
    private static final MongoDBContainer MONGO;

    static {
        if (EXTERNAL_URI == null || EXTERNAL_URI.isBlank()) {
            MONGO = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));
            MONGO.start();
        } else {
            MONGO = null;
        }
    }

    @DynamicPropertySource
    static void mongoProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.mongodb.uri",
                () -> MONGO != null ? MONGO.getReplicaSetUrl("catalog_test") : EXTERNAL_URI);
    }
}
