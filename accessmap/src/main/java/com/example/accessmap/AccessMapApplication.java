package com.example.accessmap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AccessMapApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccessMapApplication.class, args);
    }
}
