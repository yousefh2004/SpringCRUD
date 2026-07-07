package com.example.springOne;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class SpringOneApplication {

	@Bean
	CommandLineRunner runner(Environment env) {
		return args -> {
			System.out.println("jwt.secret = " + env.getProperty("jwt.secret"));
			System.out.println("jwt.expiration-ms = " + env.getProperty("jwt.expiration-ms"));
		};
	}

	public static void main(String[] args) {
		SpringApplication.run(SpringOneApplication.class, args);
	}
}