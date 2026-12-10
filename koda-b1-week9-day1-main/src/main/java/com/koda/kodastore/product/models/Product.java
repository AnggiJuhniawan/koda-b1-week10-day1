package com.koda.kodastore.product.models;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record Product(
        @Positive(message = "Product ID must be greater than zero") long id,
        @NotBlank(message = "Product name required") String name,
        @NotNull(message = "Product price required") @DecimalMin(value = "0.0", inclusive = false, message = "Price <= 0") BigDecimal price,
        @Min(value = 0, message = "Product Stock <= 0") int stock) {
}
