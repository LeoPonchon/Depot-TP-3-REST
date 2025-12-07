package org.test.rest.agence.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan(basePackages = {
        "org.test.rest.agence.model"
})

@EnableJpaRepositories(basePackages = {
        "org.test.rest.agence.repository"
})

@SpringBootApplication(scanBasePackages = {
        "org.test.rest.agence.service",
        "org.test.rest.agence.controller",
        "org.test.rest.agence.data",
        "org.test.rest.agence.config"
})

public class Application {
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
}

