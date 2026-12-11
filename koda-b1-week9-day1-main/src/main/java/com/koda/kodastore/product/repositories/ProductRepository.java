package com.koda.kodastore.product.repositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodastore.product.models.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // Optional<Product> findById(long id);
    // List<Product> findAfter(long afterid, int limit);
    // Product create(String name, BigDecimal price, int stock);
    // boolean insertIfAbsent(Product product);
    // Optional<Product> update(Product product);
    // boolean deleteById(long id);

    // Select * from products where id > ? ORDER BY id ASC LIMIT ?
    List<Product> findByIdGreaterThanOrderByIdAsc(
            Long afterId, Pageable pageable);
}
