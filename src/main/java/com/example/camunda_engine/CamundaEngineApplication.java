package com.example.camunda_engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class CamundaEngineApplication {
	private static final Logger log = LoggerFactory.getLogger(CamundaEngineApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(CamundaEngineApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onApplicationReady() {
		log.warn("[APP-READY] Spring Boot est lance correctement.");
	}

}
