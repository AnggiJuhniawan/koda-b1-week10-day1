package com.koda.kodastore.product.dtos;

import java.util.List;

import com.koda.kodastore.product.models.ProductPage;

public record ProductPageResponse(
        List<ProductResponse> items,
        Long nextCursor,
        boolean hasMore) {
    public static ProductPageResponse from(ProductPage page) {
        List<ProductResponse> items = page.items()
                .stream()
                .map(ProductResponse::from)
                .toList();

        return new ProductPageResponse(items, page.nextCursor(), page.hasMore());
    }
}

// @ConfigurationProperties(prefix = "kodastore.product")
// public record ProductProperties(
// BigDecimal minPrice, int maxPageSize) {
// }
