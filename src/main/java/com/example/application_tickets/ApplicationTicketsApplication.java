package com.example.application_tickets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ApplicationTicketsApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApplicationTicketsApplication.class, args);
	}

}
