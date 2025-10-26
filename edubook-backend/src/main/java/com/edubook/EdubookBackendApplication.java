package com.edubook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class EdubookBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(EdubookBackendApplication.class, args);
    }

}