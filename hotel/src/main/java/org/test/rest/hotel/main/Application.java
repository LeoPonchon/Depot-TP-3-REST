package org.test.rest.hotel.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan(basePackages = {
        "org.test.rest.hotel.model"
})

@EnableJpaRepositories(basePackages = {
        "org.test.rest.hotel.repository"
})

@SpringBootApplication(scanBasePackages = {
        "org.test.rest.hotel.service",
        "org.test.rest.hotel.config",
        "org.test.rest.hotel.controller",
        "org.test.rest.hotel.data"
})

public class Application {
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
}

