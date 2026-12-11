package com.koda.kodastore.product.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import com.koda.kodastore.product.models.Product;
import com.koda.kodastore.product.repositories.InMemoryProductRepository;

class InMemoryProductRepositoryTest {

    @Test
    void shouldAllowOnlyOneInsertForSameId()
            throws Exception {

        var repository = new InMemoryProductRepository();

        var product = new Product(
                100L,
                "Concurrent Product",
                new BigDecimal("100000"),
                10);

        List<Callable<Boolean>> tasks = new ArrayList<>();

        for (int i = 0; i < 50; i++) {

            tasks.add(
                    () -> repository.insertIfAbsent(product));

        }

        try (var executor = Executors.newFixedThreadPool(8)) {

            List<Future<Boolean>> results = executor.invokeAll(
                    tasks,
                    5,
                    TimeUnit.SECONDS);

            int successfulInserts = 0;

            for (Future<Boolean> result : results) {

                assertFalse(result.isCancelled());

                if (result.get()) {
                    successfulInserts++;
                }

            }

            assertEquals(1, successfulInserts);

            assertEquals(
                    product,
                    repository.findById(100L).orElseThrow());

        }

    }
}