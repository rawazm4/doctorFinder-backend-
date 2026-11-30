package com.doctorfinder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.doctorfinder.repository")
@EntityScan("com.doctorfinder.model")
public class DoctorFinderApplication {
	public static void main(String[] args) {
		SpringApplication.run(DoctorFinderApplication.class, args);
	}

}
