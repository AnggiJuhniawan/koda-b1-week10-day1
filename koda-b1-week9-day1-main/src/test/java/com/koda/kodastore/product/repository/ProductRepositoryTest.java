package com.koda.kodastore.product.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.koda.kodastore.product.models.Product;
import com.koda.kodastore.product.repositories.ProductRepository;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class ProductRepositoryTest {
    @Autowired
    private ProductRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldDemonstrateEntityLifecycle() {
        // Transient
        Product product = new Product(
                "LifeCycle Product",
                new BigDecimal("50000.00"),
                10);

        assertFalse(entityManager.contains(product));
        System.out.println("TRANSIENT");

        // Managed
        entityManager.persist(product);
        assertTrue(entityManager.contains(product));
        assertNotNull(product.getId());
        System.out.println("MANAGED");

        // Menyamakan data
        entityManager.flush();

        // DETACHED
        entityManager.detach(product);
        assertFalse(entityManager.contains(product));
        System.out.println("DETACHED");

        product.updateDetails("Lifecycle Product Update",
                new BigDecimal("20000.00"), 15);

        // DETACHED - MERGE. KEMBALI KE MANAGED INSTANCE
        Product managedProduct = entityManager.merge(product);
        assertTrue(entityManager.contains(managedProduct));
        assertFalse(entityManager.contains(product));
        assertNotSame(product, managedProduct);
        assertEquals("Lifecycle Product Update", managedProduct.getName());

        // REMOVED
        Long id = managedProduct.getId();
        entityManager.remove(managedProduct);
        entityManager.flush();
        entityManager.clear();

        assertTrue(repository.findById(id).isEmpty());
        System.out.println("REMOVED");
    }
}
