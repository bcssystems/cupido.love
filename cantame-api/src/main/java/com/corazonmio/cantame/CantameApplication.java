package com.corazonmio.cantame;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CantameApplication {

	public static void main(String[] args) {
		SpringApplication.run(CantameApplication.class, args);
	}

}
