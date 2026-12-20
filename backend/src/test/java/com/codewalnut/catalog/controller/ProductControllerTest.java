package com.codewalnut.catalog.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.codewalnut.catalog.dto.request.ProductSearchRequest;
import com.codewalnut.catalog.dto.response.PagedResponse;
import com.codewalnut.catalog.dto.response.ProductResponse;
import com.codewalnut.catalog.model.Category;
import com.codewalnut.catalog.service.ProductService;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web-layer slice test: request binding, validation, status codes and the error format from
 * {@code GlobalExceptionHandler}. The service is mocked, so no database is involved.
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final String SEARCH = "/api/products/search";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void returns200WithPagedBody() throws Exception {
        when(productService.searchProducts(any())).thenReturn(new PagedResponse<>(
                List.of(new ProductResponse("FIX-001", "Alpha Drill", Category.TOOLS, 10_000)), 0, 2, 3, 2));

        mockMvc.perform(get(SEARCH).param("q", "alpha").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {"items":[{"id":"FIX-001","name":"Alpha Drill","category":"TOOLS","priceCents":10000}],
                         "page":0,"size":2,"total":3,"totalPages":2}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void bindsAndTrimsParametersWithDefaults() throws Exception {
        when(productService.searchProducts(any())).thenReturn(new PagedResponse<>(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get(SEARCH).param("q", "  Alpha ").param("category", " OFFICE "))
                .andExpect(status().isOk());

        verify(productService).searchProducts(new ProductSearchRequest("Alpha", "OFFICE", 0, 20));
    }

    static Stream<Arguments> invalidParameters() {
        return Stream.of(
                Arguments.of("page", "-1", "must be between 0 and 1000"),
                Arguments.of("page", "1001", "must be between 0 and 1000"),
                Arguments.of("size", "0", "must be between 1 and 100"),
                Arguments.of("size", "101", "must be between 1 and 100"),
                Arguments.of("size", "abc", "must be a valid integer"),
                Arguments.of("page", "1.5", "must be a valid integer"),
                Arguments.of("page", "99999999999", "must be a valid integer"),
                Arguments.of("q", "a".repeat(81), "must be at most 80 characters after trimming"),
                Arguments.of("category", "TO", "must be one of TOOLS, OFFICE, ELECTRONICS"),
                Arguments.of("category", "tools", "must be one of TOOLS, OFFICE, ELECTRONICS"));
    }

    @ParameterizedTest(name = "{0}={1} -> 400")
    @MethodSource("invalidParameters")
    void returns400ProblemDetailForInvalidParameter(String param, String value, String message) throws Exception {
        mockMvc.perform(get(SEARCH).param(param, value))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid request parameters"))
                .andExpect(jsonPath("$.instance").value(SEARCH))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value(param))
                .andExpect(jsonPath("$.errors[0].message").value(message));

        verify(productService, never()).searchProducts(any());
    }

    @Test
    void reportsAllInvalidFieldsSortedByName() throws Exception {
        mockMvc.perform(get(SEARCH).param("size", "0").param("page", "-1").param("category", "X"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field").value(contains("category", "page", "size")));
    }

    @Test
    void returns405ForUnsupportedMethod() throws Exception {
        mockMvc.perform(post(SEARCH))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void returns500WithoutLeakingInternals() throws Exception {
        when(productService.searchProducts(any())).thenThrow(new IllegalStateException("db password is hunter2"));

        mockMvc.perform(get(SEARCH))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred."))
                .andExpect(content().string(not(containsString("hunter2"))));
    }
}
