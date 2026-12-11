package com.koda.kodastore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.koda.kodastore.product.repositories.InMemoryProductRepository;
import com.koda.kodastore.product.repositories.ProductRepository;

@Configuration(proxyBeanMethods = false)
@Profile("dev")
public class BeanResolutionDemoConfiguration {
    @Bean // mendaftarkan object repository kedua
    public ProductRepository demoProductRepository() {
        return new InMemoryProductRepository();
    }
}