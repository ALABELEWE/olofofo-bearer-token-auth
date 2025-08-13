package com.blogsite.olofofo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableJpaAuditing
public class OlofofoApplication {

	public static void main(String[] args) {
		SpringApplication.run(OlofofoApplication.class, args);
	}

}
