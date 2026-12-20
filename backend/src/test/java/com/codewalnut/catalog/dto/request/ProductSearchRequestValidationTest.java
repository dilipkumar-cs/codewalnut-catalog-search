package com.codewalnut.catalog.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ProductSearchRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    private static Set<String> invalidFields(ProductSearchRequest request) {
        return validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    @Test
    void appliesDefaultsAndTrims() {
        ProductSearchRequest request = new ProductSearchRequest("  Alpha  ", " TOOLS ", null, null);

        assertThat(request.q()).isEqualTo("Alpha");
        assertThat(request.category()).isEqualTo("TOOLS");
        assertThat(request.page()).isZero();
        assertThat(request.size()).isEqualTo(20);
        assertThat(invalidFields(request)).isEmpty();
    }

    @Test
    void allNullsIsAValidBroadSearch() {
        assertThat(invalidFields(new ProductSearchRequest(null, null, null, null))).isEmpty();
    }

    @Test
    void queryLengthIsCheckedAfterTrimming() {
        String eighty = "a".repeat(80);

        assertThat(invalidFields(new ProductSearchRequest("   " + eighty + "   ", null, 0, 20))).isEmpty();
        assertThat(invalidFields(new ProductSearchRequest(eighty + "a", null, 0, 20))).containsExactly("q");
    }

    @ParameterizedTest
    @ValueSource(strings = {"TOOLS", "OFFICE", "ELECTRONICS", "", "  "})
    void acceptsKnownCategoriesOrBlank(String category) {
        assertThat(invalidFields(new ProductSearchRequest(null, category, 0, 20))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"TO", "tools", "Tools", "TOOLS|OFFICE", "TOOLSX", "FOOD"})
    void rejectsUnknownOrWrongCaseCategory(String category) {
        assertThat(invalidFields(new ProductSearchRequest(null, category, 0, 20))).containsExactly("category");
    }

    @ParameterizedTest(name = "page={0}, size={1} is valid")
    @CsvSource({"0,1", "0,100", "1000,20", "1000,100"})
    void acceptsBoundaryPageAndSize(int page, int size) {
        assertThat(invalidFields(new ProductSearchRequest(null, null, page, size))).isEmpty();
    }

    @ParameterizedTest(name = "page={0}, size={1} -> invalid {2}")
    @CsvSource({"-1,20,page", "1001,20,page", "0,0,size", "0,101,size", "0,-5,size"})
    void rejectsOutOfRangePageAndSize(int page, int size, String field) {
        assertThat(invalidFields(new ProductSearchRequest(null, null, page, size))).containsExactly(field);
    }

    @Test
    void reportsEveryInvalidFieldAtOnce() {
        assertThat(invalidFields(new ProductSearchRequest("x".repeat(81), "NOPE", -1, 0)))
                .containsExactlyInAnyOrder("q", "category", "page", "size");
    }
}
