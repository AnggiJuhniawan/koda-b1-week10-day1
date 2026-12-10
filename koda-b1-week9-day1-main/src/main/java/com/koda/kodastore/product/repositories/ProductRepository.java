package com.koda.kodastore.product.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.koda.kodastore.product.models.Product;

public interface ProductRepository {
    Optional<Product> findById(long id);

    List<Product> findAfter(long afterid, int limit);

    Product create(String name, BigDecimal price, int stock);

    boolean insertIfAbsent(Product product);

    Optional<Product> update(Product product);

    boolean deleteById(long id);
}
