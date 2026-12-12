package com.openaula;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Punto de entrada del backend de OpenAula.
 * Spring Boot arranca un servidor Apache Tomcat embebido y publica la API REST.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class OpenAulaApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenAulaApplication.class, args);
    }
}
