package com.codewalnut.catalog.repository;

import com.codewalnut.catalog.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data repository for {@link Product}. The search query, which has optional filters and
 * a computed prefix range, lives in the {@link ProductRepositoryCustom} fragment.
 */
@Repository
public interface ProductRepository extends MongoRepository<Product, String>, ProductRepositoryCustom {
}
