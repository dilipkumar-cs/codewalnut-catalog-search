package com.codewalnut.catalog.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.codewalnut.catalog.dto.request.ProductSearchRequest;
import com.codewalnut.catalog.dto.response.PagedResponse;
import com.codewalnut.catalog.dto.response.ProductResponse;
import com.codewalnut.catalog.mapper.ProductMapper;
import com.codewalnut.catalog.model.Category;
import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.model.ProductSearchCriteria;
import com.codewalnut.catalog.repository.ProductRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Captor
    private ArgumentCaptor<ProductSearchCriteria> criteriaCaptor;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository, new ProductMapper());
    }

    @Test
    void passesNormalizedCriteriaToRepository() {
        when(productRepository.search(any())).thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 2), 0));

        productService.searchProducts(new ProductSearchRequest("  ALPHA ", "TOOLS", 1, 2));

        verify(productRepository).search(criteriaCaptor.capture());
        assertThat(criteriaCaptor.getValue())
                .isEqualTo(new ProductSearchCriteria("alpha", Optional.of(Category.TOOLS), 1, 2));
    }

    @Test
    void mapsRepositoryPageToPublicResponse() {
        Product drill = Product.create("FIX-001", "Alpha Drill", Category.TOOLS, 10_000, true);
        when(productRepository.search(any())).thenReturn(new PageImpl<>(List.of(drill), PageRequest.of(0, 2), 3));

        PagedResponse<ProductResponse> response =
                productService.searchProducts(new ProductSearchRequest("alpha", "", 0, 2));

        assertThat(response).isEqualTo(new PagedResponse<>(
                List.of(new ProductResponse("FIX-001", "Alpha Drill", Category.TOOLS, 10_000)), 0, 2, 3, 2));
    }
}
