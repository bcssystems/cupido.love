package com.corazonmio.cupido;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CupidoApplication {

	public static void main(String[] args) {
		SpringApplication.run(CupidoApplication.class, args);
	}

}
