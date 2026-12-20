package com.codewalnut.catalog.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Query parameters of {@code GET /api/products/search}, bound with {@code @ModelAttribute} and
 * checked with Bean Validation.
 *
 * <p>The compact constructor trims text and applies defaults <em>before</em> validation runs,
 * so the 80-character limit is checked after trimming, as the spec requires. A failed
 * constraint, or a non-numeric page/size, becomes a 400 in
 * {@link com.codewalnut.catalog.exception.GlobalExceptionHandler}.
 *
 * @param q name prefix (case-insensitive, literal); blank matches all
 * @param category exact, case-sensitive category; blank means all categories
 * @param page zero-based page index
 * @param size page size
 */
public record ProductSearchRequest(
        @Size(max = ProductSearchRequest.MAX_QUERY_LENGTH,
                message = "must be at most " + ProductSearchRequest.MAX_QUERY_LENGTH + " characters after trimming")
        String q,

        @Pattern(regexp = "^(TOOLS|OFFICE|ELECTRONICS)?$",
                message = "must be one of TOOLS, OFFICE, ELECTRONICS")
        String category,

        @Min(value = 0, message = "must be between 0 and " + ProductSearchRequest.MAX_PAGE)
        @Max(value = ProductSearchRequest.MAX_PAGE, message = "must be between 0 and " + ProductSearchRequest.MAX_PAGE)
        Integer page,

        @Min(value = ProductSearchRequest.MIN_SIZE,
                message = "must be between " + ProductSearchRequest.MIN_SIZE + " and " + ProductSearchRequest.MAX_SIZE)
        @Max(value = ProductSearchRequest.MAX_SIZE,
                message = "must be between " + ProductSearchRequest.MIN_SIZE + " and " + ProductSearchRequest.MAX_SIZE)
        Integer size) {

    public static final int MAX_QUERY_LENGTH = 80;
    public static final int DEFAULT_PAGE = 0;
    public static final int MAX_PAGE = 1000;
    public static final int DEFAULT_SIZE = 20;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;

    public ProductSearchRequest {
        q = q == null ? "" : q.strip();
        category = category == null ? "" : category.strip();
        page = page == null ? DEFAULT_PAGE : page;
        size = size == null ? DEFAULT_SIZE : size;
    }
}
