package com.operadora.incidentes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class IncidentesApplication {

    public static void main(String[] args) {
        SpringApplication.run(IncidentesApplication.class, args);
    }
}
