package com.corazonmio.cupido;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.context.annotation.Bean;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
@EntityScan(basePackages = {
        "com.corazonmio.cupido.domain.identityaccess",
        "com.corazonmio.cupido.domain.profile",
        "com.corazonmio.cupido.domain.event",
        "com.corazonmio.cupido.domain.questionnaire",
        "com.corazonmio.cupido.domain.invitation",
        "com.corazonmio.cupido.domain.questionnaire.response",
        "com.corazonmio.cupido.domain.matching",
        "com.corazonmio.cupido.domain.notification",
        "com.corazonmio.cupido.domain.partner",
        "com.corazonmio.cupido.domain.audit"
})
public class CupidoApplication {

    @Bean
    ObjectMapper questionnaireObjectMapper() {
        return new ObjectMapper();
    }

	public static void main(String[] args) {
		SpringApplication.run(CupidoApplication.class, args);
	}

}
