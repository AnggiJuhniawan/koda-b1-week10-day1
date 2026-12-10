package com.koda.kodastore.product.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import com.koda.kodastore.product.models.Product;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Repository
@Primary
public class InMemoryProductRepository implements ProductRepository {
    private static final Logger log = LoggerFactory.getLogger(InMemoryProductRepository.class);

    private final ConcurrentNavigableMap<Long, Product> products = new ConcurrentSkipListMap<>(
            Map.of(
                    1L, new Product(1L, "Keyboard", new BigDecimal("30000"), 5),
                    2L, new Product(2L, "Mouse", new BigDecimal("20000"), 55),
                    3L, new Product(3L, "Camera", new BigDecimal("10000"), 15)));

    private final AtomicLong lastId = new AtomicLong(products.lastKey());

    @PostConstruct
    public void initialize() {
        log.info("Product yepocitoli initialized with {} products", products.size());
    }

    @PreDestroy
    public void shutdown() {
        log.info("Product repository shutting down");
    }

    // GET BY ID
    @Override
    public Optional<Product> findById(long id) {
        return Optional.ofNullable(products.get(id));
    }

    // GET PRODUCT LIST
    @Override
    public List<Product> findAfter(long afterId, int limit) {
        if (afterId < 0 || limit < 1 || limit > 101) {
            throw new IllegalArgumentException("Invalid pagination parameter");
        }

        return products.tailMap(afterId, false)
                .values()
                .stream()
                .limit(limit)
                .toList();
    }

    // CREATE PRODUCT
    @Override
    public Product create(
            String name, BigDecimal price, int stock) {
        Product product;

        do {
            long id = lastId.incrementAndGet();
            product = new Product(
                    id, name, price, stock);
        } while (!insertIfAbsent(product));

        return product;
    }

    // Atomic Insert
    @Override
    public boolean insertIfAbsent(Product product) {
        Objects.requireNonNull(product, "Product is required");

        boolean inserted = products.putIfAbsent(product.id(), product) == null;

        if (inserted) {
            lastId.accumulateAndGet(product.id(), Math::max);
        }

        return inserted;
    }

    @Override
    public Optional<Product> update(Product product) {
        Objects.requireNonNull(product, "Product is Required");

        Product previous = products.replace(product.id(), product);

        return previous == null
                ? Optional.empty()
                : Optional.of(product);
    }

    @Override
    public boolean deleteById(long id) {
        return products.remove(id) != null;
    }
}
