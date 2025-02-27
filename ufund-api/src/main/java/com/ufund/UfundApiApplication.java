package com.ufund;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.ufund.api")
public class UfundApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(UfundApiApplication.class, args);
	}

}
