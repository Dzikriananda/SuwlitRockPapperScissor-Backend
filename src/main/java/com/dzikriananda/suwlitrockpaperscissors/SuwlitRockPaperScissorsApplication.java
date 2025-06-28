package com.dzikriananda.suwlitrockpaperscissors;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SuwlitRockPaperScissorsApplication {
	public static void main(String[] args) {
		SpringApplication.run(SuwlitRockPaperScissorsApplication.class, args);
	}

}
