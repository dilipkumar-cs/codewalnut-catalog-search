package com.codewalnut.catalog.integration;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.codewalnut.catalog.bootstrap.CatalogFixtures;
import com.codewalnut.catalog.config.MongoIndexConfig;
import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.support.MongoIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Full-stack tests (HTTP → controller → service → repository → real MongoDB) for the spec's
 * acceptance cases. Each test starts from the 7 spec fixtures plus 200 generated rows, so
 * fixture assertions also prove that unrelated data is filtered out.
 */
@AutoConfigureMockMvc
class ProductSearchIntegrationTest extends MongoIntegrationTest {

    private static final String SEARCH = "/api/products/search";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private MongoIndexConfig mongoIndexConfig;

    @BeforeEach
    void resetCatalog() {
        mongoTemplate.dropCollection(Product.class);
        mongoIndexConfig.ensureIndexes();
        mongoTemplate.insertAll(CatalogFixtures.EXPLICIT);
        mongoTemplate.insertAll(CatalogFixtures.generated(200));
    }

    private ResultActions search(String... params) throws Exception {
        MockHttpServletRequestBuilder request = get(SEARCH);
        for (int i = 0; i < params.length; i += 2) {
            request.queryParam(params[i], params[i + 1]);
        }
        return mockMvc.perform(request);
    }

    @Nested
    class Matching {

        @Test
        void a3_trimsAndLowercasesQueryAndNeverReturnsInactive() throws Exception {
            search("q", " ALPHA ", "category", "TOOLS")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items[*].id").value(contains("FIX-001", "FIX-002", "FIX-003")))
                    .andExpect(jsonPath("$.total").value(3));
        }

        @Test
        void a4_plusSignIsMatchedLiterally() throws Exception {
            search("q", "A+B")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items[*].id").value(contains("FIX-005")))
                    .andExpect(jsonPath("$.total").value(1));
        }

        @Test
        void a4_regexWildcardMatchesNothing() throws Exception {
            search("q", ".*")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").value(empty()))
                    .andExpect(jsonPath("$.total").value(0))
                    .andExpect(jsonPath("$.totalPages").value(0));
        }

        @Test
        void a5_combinesQueryAndCategoryWithAnd() throws Exception {
            search("q", "alpha", "category", "OFFICE")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items[*].id").value(contains("FIX-007")));
        }

        @Test
        void a5_unknownCategoryIs400() throws Exception {
            search("category", "TO").andExpect(status().isBadRequest());
        }

        @Test
        void blankQueryReturnsAllActiveProductsSortedByNameThenId() throws Exception {
            // 6 active fixtures + 190 active generated rows (every 20th of 200 is inactive).
            search("size", "4")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.total").value(196))
                    .andExpect(jsonPath("$.totalPages").value(49))
                    .andExpect(jsonPath("$.items[*].id").value(contains("FIX-005", "FIX-006", "FIX-001", "FIX-002")));
        }

        @Test
        void responseNeverContainsInternalFields() throws Exception {
            search("q", "alpha")
                    .andExpect(jsonPath("$.items[0].nameKey").doesNotExist())
                    .andExpect(jsonPath("$.items[0].active").doesNotExist());
        }

        @Test
        void excludesProductAfterItBecomesInactive() throws Exception {
            mongoTemplate.updateFirst(
                    query(where(Product.Fields.ID).is("FIX-003")),
                    Update.update(Product.Fields.ACTIVE, false),
                    Product.class);

            search("q", "alpha", "category", "TOOLS")
                    .andExpect(jsonPath("$.items[*].id").value(contains("FIX-001", "FIX-002")));
        }
    }

    @Nested
    class Pagination {

        @Test
        void a6_firstPage() throws Exception {
            search("q", "alpha", "category", "TOOLS", "size", "2", "page", "0")
                    .andExpect(jsonPath("$.items[*].id").value(contains("FIX-001", "FIX-002")))
                    .andExpect(jsonPath("$.page").value(0))
                    .andExpect(jsonPath("$.size").value(2))
                    .andExpect(jsonPath("$.total").value(3))
                    .andExpect(jsonPath("$.totalPages").value(2));
        }

        @Test
        void a6_lastPage() throws Exception {
            search("q", "alpha", "category", "TOOLS", "size", "2", "page", "1")
                    .andExpect(jsonPath("$.items[*].id").value(contains("FIX-003")))
                    .andExpect(jsonPath("$.total").value(3));
        }

        @Test
        void a6_pageBeyondLastIsEmptyWithSameTotal() throws Exception {
            search("q", "alpha", "category", "TOOLS", "size", "2", "page", "2")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").value(empty()))
                    .andExpect(jsonPath("$.total").value(3))
                    .andExpect(jsonPath("$.totalPages").value(2));
        }

        @Test
        void defaultsToFirstPageOfTwenty() throws Exception {
            search()
                    .andExpect(jsonPath("$.page").value(0))
                    .andExpect(jsonPath("$.size").value(20))
                    .andExpect(jsonPath("$.items").value(hasSize(20)));
        }

        @Test
        void a7_noMatchesHasZeroTotalAndZeroPages() throws Exception {
            search("q", "zzz-no-such-product")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.total").value(0))
                    .andExpect(jsonPath("$.totalPages").value(0));
        }

        @Test
        void a7_outOfRangePagingIs400() throws Exception {
            search("page", "1001").andExpect(status().isBadRequest());
            search("size", "abc").andExpect(status().isBadRequest());
        }
    }
}
