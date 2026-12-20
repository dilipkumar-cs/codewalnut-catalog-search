package com.codewalnut.catalog.controller;

import com.codewalnut.catalog.dto.request.ProductSearchRequest;
import com.codewalnut.catalog.dto.response.PagedResponse;
import com.codewalnut.catalog.dto.response.ProductResponse;
import com.codewalnut.catalog.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handles HTTP only: binds and validates the request, delegates to the service, and returns
 * the response. Validation failures are turned into 400 responses by
 * {@link com.codewalnut.catalog.exception.GlobalExceptionHandler}.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * {@code GET /api/products/search?q=&category=&page=&size=}
     *
     * @return 200 with one page of matching products; 400 if any parameter is invalid
     */
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<ProductResponse>> searchProducts(
            @Valid @ModelAttribute ProductSearchRequest request) {
        return ResponseEntity.ok(productService.searchProducts(request));
    }
}
