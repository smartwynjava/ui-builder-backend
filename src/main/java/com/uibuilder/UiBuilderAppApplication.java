package com.uibuilder;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class UiBuilderAppApplication {
	
	private static final Logger log = LoggerFactory.getLogger(UiBuilderAppApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(UiBuilderAppApplication.class, args);
		log.info("Start UI-Builder Application");
		System.err.println("Now >>>>" + LocalDateTime.now() + "<<<< Now");
	}

}
