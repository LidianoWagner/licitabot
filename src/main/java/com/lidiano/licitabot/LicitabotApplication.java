package com.lidiano.licitabot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LicitabotApplication {

    public static void main(String[] args) {
        SpringApplication.run(LicitabotApplication.class, args);
    }

}
