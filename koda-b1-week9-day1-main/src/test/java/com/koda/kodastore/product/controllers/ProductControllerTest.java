package com.koda.kodastore.product.controllers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.koda.kodastore.config.CorsProperties;
import com.koda.kodastore.product.exception.ProductRuleViolationException;
import com.koda.kodastore.product.models.Product;
import com.koda.kodastore.product.services.ProductService;

@WebMvcTest(ProductController.class)
@ActiveProfiles("test")
@EnableConfigurationProperties(CorsProperties.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService service;

    @Test
    void shouldReturnProductWhenIdExists()
            throws Exception {

        Product product = new Product(
                1L,
                "Keyboard",
                new BigDecimal("30000"),
                5);

        when(service.findById(1L))
                .thenReturn(Optional.of(product));

        mockMvc.perform(
                get("/api/v1/products/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.price").value(30000))
                .andExpect(jsonPath("$.available").value(true));

        verify(service).findById(1L);
    }

    @Test
    void shouldReturn404WhenProductDoesNotExist()
            throws Exception {

        when(service.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(
                get("/api/v1/products/999"))
                .andExpect(status().isNotFound());

        verify(service).findById(999L);
    }

    @Test
    void shouldReturn400WhenProductIdIsInvalid()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/products/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldCreateProduct()
            throws Exception {

        BigDecimal price = new BigDecimal("150000");

        Product product = new Product(
                4L,
                "Monitor",
                price,
                10);

        when(service.create("Monitor", price, 10))
                .thenReturn(product);

        String requestBody = """
                {
                    "name": "Monitor",
                    "price": 150000,
                    "stock": 10
                }
                """;

        mockMvc.perform(
                post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "/api/v1/products/4"))
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.name").value("Monitor"));

        verify(service).create("Monitor", price, 10);
    }

    @Test
    void shouldRejectInvalidProductRequest()
            throws Exception {

        String requestBody = """
                {
                    "name": "",
                    "price": -500,
                    "stock": -1
                }
                """;

        mockMvc.perform(
                post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldReturn422WhenBusinessRuleFails()
            throws Exception {

        BigDecimal price = new BigDecimal("500");

        when(service.create("Invalid Product", price, 10))
                .thenThrow(
                        new ProductRuleViolationException(
                                "Minimum product price is IDR 1000"));

        String requestBody = """
                {
                    "name": "Invalid Product",
                    "price": 500,
                    "stock": 10
                }
                """;

        mockMvc.perform(
                post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().is(422))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.detail").value(
                        "Minimum product price is IDR 1000"));
    }
}