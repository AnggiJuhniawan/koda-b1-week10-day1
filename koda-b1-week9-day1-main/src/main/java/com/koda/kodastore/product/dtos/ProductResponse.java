package com.koda.kodastore.product.dtos;

import java.math.BigDecimal;

import com.koda.kodastore.product.models.Product;

public record ProductResponse(
        long id,
        String name,
        BigDecimal price,
        boolean available) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.id(),
                product.name(),
                product.price(),
                product.stock() > 0);
    }
}
