package com.koda.kodastore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class KodastoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(KodastoreApplication.class, args);
	}

}
