package com.koda.kodastore.product.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SaveProductRequest(
        @NotBlank(message = "Product name is required") @Size(max = 120, message = "Product name cannot exceed 120 characters") String name,

        @NotNull(message = "Product price is required") @DecimalMin(value = "0.01", message = "Product price must be greater than zero") @Digits(integer = 12, fraction = 2, message = "Invalid product price precision") BigDecimal price,

        @NotNull(message = "Product stock is required") @PositiveOrZero(message = "Product stock cannot be negative") @Max(value = 1_000_000, message = "Product stoct over") Integer stock) {
}
