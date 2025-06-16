package com.dzikriananda.multimatic_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;


@SpringBootApplication
@EnableCaching
public class MultimaticBackendAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(MultimaticBackendAppApplication.class, args);
	}

}
