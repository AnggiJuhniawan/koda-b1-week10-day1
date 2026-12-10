package com.koda.kodastore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {
    @Bean
    public OpenAPI kodaStoreOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("KodaStore")
                        .description("Product Management KodaStore Ecommerce")
                        .version("v1"));

    }
}
