package com.koda.kodastore.product.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional(readOnly = true)
    public Optional<Product> findById(long id) {
        validateId(id);
        return repository.findById(id);
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public ProductPage findPage(Long afterId, int size) {
        if (afterId < 0) {
            throw new InvalidProductRequestException("Tidak boleh negativ");
        }

        if (size < 1 || size > properties.maxPageSize()) {
            throw new InvalidProductRequestException("Page size must be between 1 and 100");
        }

        // tambahkan
        var pageable = PageRequest.of(0, size + 1);

        List<Product> results = repository.findByIdGreaterThanOrderByIdAsc(afterId, pageable);

        boolean hasMore = results.size() > size;
        List<Product> items = hasMore
                ? results.subList(0, size)
                : results;

        Long nextCursor = hasMore
                ? items.getLast().getId()
                : null;

        return new ProductPage(items, nextCursor);
    }

    // CREATE
    @TrackExecutionTime
    @Transactional
    public Product create(String name, BigDecimal price, int stock) {
        validatePrice(price);

        Product product = new Product(normalizeName(name), price, stock);

        return repository.save(product);
    }

    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(properties.minPrice()) < 0) {
            throw new ProductRuleViolationException("Minimum product price is IDR 1000");
        }
    }

    // UPDATE
    @TrackExecutionTime
    @Transactional
    public Optional<Product> update(
            long id, String name, BigDecimal price, int stock) {
        validateId(id);
        validatePrice(price);

        return repository.findById(id)
                .map(product -> {
                    product.updateDetails(
                            normalizeName(name), price, stock);
                    return repository.save(product);
                    // return product;
                });
    }

    // DELETE
    @TrackExecutionTime
    @Transactional
    public boolean deleteById(long id) {
        validateId(id);
        return repository.findById(id)
                .map(product -> {
                    repository.delete(product);
                    return true;
                }).orElse(false);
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
