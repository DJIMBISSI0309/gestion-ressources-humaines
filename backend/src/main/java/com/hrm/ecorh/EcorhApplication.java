package com.hrm.ecorh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
// @EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl")
public class EcorhApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcorhApplication.class, args);
	}

}
