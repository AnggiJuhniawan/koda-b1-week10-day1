package com.koda.kodastore.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.koda.kodastore.product.config.ProductProperties;
import com.koda.kodastore.product.services.ProductService;

@Configuration(proxyBeanMethods = false)
@Profile("dev")
public class DevelopmentConfiguration {
    private static final Logger log = LoggerFactory.getLogger(
            DevelopmentConfiguration.class);

    @Bean
    public ApplicationRunner developmentStartupLogger(ProductProperties properties) {
        return args -> {
            log.info("Development environment is active");

            log.info("Product configuration: minPrice={}, maxPageSize={}",
                    properties.minPrice(), properties.maxPageSize());
        };
    }

    @Bean
    @ConditionalOnProperty(prefix = "kodastore.demo", name = "proxy-enabled", havingValue = "true")
    public ApplicationRunner proxyDemonstracion(ProductService productService) {
        return args -> {
            log.info("[DEMO] Is AOP Proxy: {}", AopUtils.isAopProxy(productService));
            log.info("[DEMO] Is CGLIB Proxy: {}", AopUtils.isCglibProxy(productService));

            // CASE 1
            log.info("[DEMO] Case 1: Direct proxy invocation");
            var directResult = productService.findById(1L);
            log.info("[DEMO] Case 1: Product found: {}", directResult.isPresent());

            // Case 2
            log.info("[DEMO] Case 2: Self-Invocation");
            var selfResult = productService.findByIdViaSelfInvocation(1L);
            log.info("[DEMO] Case 2: Product found: {}", selfResult.isPresent());
        };
    }
}
