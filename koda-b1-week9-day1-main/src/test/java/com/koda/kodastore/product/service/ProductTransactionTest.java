package com.koda.kodastore.product.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.koda.kodastore.product.exception.ProductRuleViolationException;
import com.koda.kodastore.product.models.Product;
import com.koda.kodastore.product.repositories.ProductRepository;
import com.koda.kodastore.product.services.ProductService;

@SpringBootTest
@ActiveProfiles("dev")
class ProductTransactionTest {
    @Autowired
    private ProductRepository repository;
    @Autowired
    private ProductService service;
    @Autowired
    private PlatformTransactionManager transactionManager;

    // Dirty Checking + Commit
    @Test
    void shouldCommitProductChangesWithoutExplicitSave() {
        Product initial = repository.saveAndFlush(
                new Product("Commit Test Product", new BigDecimal("50000.00"), 9));

        Long id = initial.getId();

        try {
            service.update(id,
                    "Commit Test Product Updated", new BigDecimal("80000.00"), 5).orElseThrow();

            Product result = repository.findById(id)
                    .orElseThrow();

            assertEquals("Commit Test Product Updated", result.getName());
            assertEquals(5, result.getStock());
        } finally {
            repository.deleteById(id);
        }
    }

    // Transaction ROllback
    @Test
    void shouldRollbackYangGagalBangJadiKaloAdaYangGagalDiRollback() {
        Product first = repository.saveAndFlush(new Product("Rollback Product A", new BigDecimal("80000.00"), 88));

        Product second = repository.saveAndFlush(new Product("Rollback Product B", new BigDecimal("66000.00"), 77));

        Long firstId = first.getId();
        Long secondId = second.getId();

        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        try {
            assertThrows(ProductRuleViolationException.class, () -> transaction.executeWithoutResult(status -> {
                // Operasi 1
                service.update(firstId, "Rollback Product A", new BigDecimal("50000.00"), 55).orElseThrow();
                repository.flush();
                // Operasi 2
                service.update(secondId, "Rollback Product B", new BigDecimal("1.00"), 1).orElseThrow();
            }));

            Product resultA = repository.findById(firstId)
                    .orElseThrow();
            Product resultB = repository.findById(secondId)
                    .orElseThrow();
            assertEquals(88, resultA.getStock());
            assertEquals(77, resultB.getStock());
        } finally {
            repository.deleteById(firstId);
            repository.deleteById(secondId);
        }
    }
}
