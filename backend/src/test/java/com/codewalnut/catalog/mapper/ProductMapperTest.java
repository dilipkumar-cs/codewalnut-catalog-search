package com.codewalnut.catalog.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.codewalnut.catalog.dto.request.ProductSearchRequest;
import com.codewalnut.catalog.dto.response.ProductResponse;
import com.codewalnut.catalog.model.Category;
import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.model.ProductSearchCriteria;
import org.junit.jupiter.api.Test;

class ProductMapperTest {

    private final ProductMapper mapper = new ProductMapper();

    @Test
    void responseExposesOnlyPublicFields() {
        Product product = Product.create("FIX-001", "Alpha Drill", Category.TOOLS, 10_000, true);

        assertThat(mapper.toResponse(product))
                .isEqualTo(new ProductResponse("FIX-001", "Alpha Drill", Category.TOOLS, 10_000));
    }

    @Test
    void criteriaLowercasesQueryAndKeepsRegexCharactersLiteral() {
        ProductSearchCriteria criteria = mapper.toCriteria(new ProductSearchRequest(" A+B .* ", "", 0, 20));

        assertThat(criteria.prefix()).isEqualTo("a+b .*");
        assertThat(criteria.category()).isEmpty();
    }

    @Test
    void criteriaCarriesCategoryAndPaging() {
        ProductSearchCriteria criteria = mapper.toCriteria(new ProductSearchRequest("alpha", "OFFICE", 3, 7));

        assertThat(criteria.category()).contains(Category.OFFICE);
        assertThat(criteria.page()).isEqualTo(3);
        assertThat(criteria.size()).isEqualTo(7);
        assertThat(criteria.offset()).isEqualTo(21L);
    }

    @Test
    void maximumOffsetDoesNotOverflow() {
        assertThat(mapper.toCriteria(new ProductSearchRequest("", "", 1000, 100)).offset()).isEqualTo(100_000L);
    }
}
