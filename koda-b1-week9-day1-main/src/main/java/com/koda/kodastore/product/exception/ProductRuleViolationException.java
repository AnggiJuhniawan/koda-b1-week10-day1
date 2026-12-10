package com.koda.kodastore.product.exception;

public class ProductRuleViolationException extends RuntimeException {
    public ProductRuleViolationException(String message) {
        super(message);
    }
}
