package com.koda.kodastore.product.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodastore.common.aspect.TrackExecutionTime;
import com.koda.kodastore.product.config.ProductProperties;
import com.koda.kodastore.product.exception.InvalidProductRequestException;
import com.koda.kodastore.product.exception.ProductRuleViolationException;
import com.koda.kodastore.product.models.Product;
import com.koda.kodastore.product.models.ProductPage;
import com.koda.kodastore.product.repositories.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
    // @Value("${kodastore.product.max-page-size}")
    // private int maxPageSize;
    // private static final int MAX_PAGE_SIZE = 100;
    // @Value("${kodastore.product.min-price}")
    // private BigDecimal minPrice;
    // private static final BigDecimal MIN_PRODUCT_PRICE = new BigDecimal("1000");
    private final ProductRepository repository;
    private final ProductProperties properties;

    // public ProductService(@Qualifier("demoProductRepository") ProductRepository
    // repository,
    // ProductProperties properties) {
    // this.repository = repository;
    // this.properties = properties;
    // }

    public Optional<Product> findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    @TrackExecutionTime
    public Optional<Product> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("id <= 0");
        }
        return repository.findById(id);
    }

    @TrackExecutionTime
    public ProductPage findPage(long afterId, int size) {
        if (afterId < 0) {
            throw new InvalidProductRequestException("Tidak boleh negativ");
        }

        if (size < 1 || size > properties.maxPageSize()) {
            throw new InvalidProductRequestException("Page size must be between 1 and 100");
        }

        List<Product> results = repository.findAfter(afterId, size + 1);

        boolean hasMore = results.size() > size;
        List<Product> items = hasMore
                ? results.subList(0, size)
                : results;

        Long nextCursor = hasMore
                ? items.getLast().id()
                : null;

        return new ProductPage(items, nextCursor);
    }

    // CREATE
    @TrackExecutionTime
    public Product create(String name, BigDecimal price, int stock) {
        validatePrice(price);

        String normalizedName = normalizeName(name);

        return repository.create(normalizedName, price, stock);
    }

    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(properties.minPrice()) < 0) {
            throw new ProductRuleViolationException("Minimum product price is IDR 1000");
        }
    }

    // UPDATE
    @TrackExecutionTime
    public Optional<Product> update(
            long id, String name, BigDecimal price, int stock) {
        validateId(id);
        validatePrice(price);
        Product replacement = new Product(id, normalizeName(name), price, stock);
        return repository.update(replacement);
    }

    // DELETE
    @TrackExecutionTime
    public boolean deleteById(long id) {
        validateId(id);
        return repository.deleteById(id);
    }

    private String normalizeName(String name) {
        return name == null
                ? null
                : name.strip();
    }

    private void validateId(long id) {
        if (id <= 0) {
            throw new InvalidProductRequestException("Product ID <= 0");
        }
    }
}
