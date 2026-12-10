package com.koda.kodastore.product.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.koda.kodastore.product.config.ProductProperties;
import com.koda.kodastore.product.models.Product;
import com.koda.kodastore.product.repositories.ProductRepository;
import com.koda.kodastore.product.services.ProductService;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    private ProductRepository repository;
    private ProductService service;

    @BeforeEach
    void setup() {
        ProductProperties properties = new ProductProperties(
                new BigDecimal("1000"), 20);

        service = new ProductService(repository, properties);
    }

    @Test
    void shouldReturnProductWhenIdExists() {
        // Arrange
        Product product = new Product(
                1L,
                "Keyboard",
                new BigDecimal("30000"), 5);

        when(repository.findById(1L))
                .thenReturn(Optional.of(product));

        // ACT
        Optional<Product> result = service.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(product, result.orElseThrow());

        verify(repository).findById(1L);
    }

    // Product NOT FOUND
    @Test
    void shouldReturnEmptyWhenProductDoesNotExists() {
        // Arrange
        when(repository.findById(999L))
                .thenReturn(Optional.empty());
        // Act
        Optional<Product> result = service.findById(999L);

        // Assert
        assertTrue(result.isEmpty());
        verify(repository).findById(999L);
    }
    // @ParameterizedTest
    // @ValueSource(longs = {0L, -100L, 500L, 999L})
}
