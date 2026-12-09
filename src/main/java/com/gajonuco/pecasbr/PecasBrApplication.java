package com.gajonuco.pecasbr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PecasBrApplication {
    public static void main(String[] args) {
        SpringApplication.run(PecasBrApplication.class, (String[])args);
    }
}

