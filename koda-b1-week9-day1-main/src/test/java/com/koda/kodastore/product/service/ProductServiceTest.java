// package com.koda.kodastore.product.service;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertThrows;
// import static org.junit.jupiter.api.Assertions.assertTrue;
// import static org.mockito.Mockito.mock;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.verifyNoInteractions;
// import static org.mockito.Mockito.when;

// import java.math.BigDecimal;
// import java.util.Optional;

// import org.junit.jupiter.api.Test;

// import com.koda.kodastore.product.models.Product;
// import com.koda.kodastore.product.repositories.ProductRepository;
// import com.koda.kodastore.product.services.ProductService;

// class ProductServiceTest {

// @Test
// void shouldReturnProductWhenIdExists() {

// // ARRANGE:
// ProductRepository repository = mock(ProductRepository.class);

// Product product = new Product(
// 1L,
// "Keyboard",
// new BigDecimal("350000"),
// 10);

// when(repository.findById(1L))
// .thenReturn(Optional.of(product));

// ProductService service = new ProductService(repository);

// // ACT:
// Optional<Product> result = service.findById(1L);

// // ASSERT:
// assertTrue(result.isPresent());

// assertEquals(product, result.orElseThrow());

// verify(repository).findById(1L);

// }

// @Test
// void shouldReturnEmptyWhenProductDoesNotExist() {

// ProductRepository repository = mock(ProductRepository.class);

// when(repository.findById(999L))
// .thenReturn(Optional.empty());

// ProductService service = new ProductService(repository);

// assertTrue(service.findById(999L).isEmpty());

// }

// @Test
// void shouldRejectInvalidProductId() {

// ProductRepository repository = mock(ProductRepository.class);

// ProductService service = new ProductService(repository);

// assertThrows(
// IllegalArgumentException.class,
// () -> service.findById(-1L));

// verifyNoInteractions(repository);

// }
// }