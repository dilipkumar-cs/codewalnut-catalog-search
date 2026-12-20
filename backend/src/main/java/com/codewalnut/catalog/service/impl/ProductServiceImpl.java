package com.codewalnut.catalog.service.impl;

import com.codewalnut.catalog.dto.request.ProductSearchRequest;
import com.codewalnut.catalog.dto.response.PagedResponse;
import com.codewalnut.catalog.dto.response.ProductResponse;
import com.codewalnut.catalog.mapper.ProductMapper;
import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.model.ProductSearchCriteria;
import com.codewalnut.catalog.repository.ProductRepository;
import com.codewalnut.catalog.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public PagedResponse<ProductResponse> searchProducts(ProductSearchRequest request) {
        ProductSearchCriteria criteria = productMapper.toCriteria(request);
        Page<Product> page = productRepository.search(criteria);
        log.debug("Product search {} matched {} products", criteria, page.getTotalElements());
        return PagedResponse.from(page, productMapper::toResponse);
    }
}
