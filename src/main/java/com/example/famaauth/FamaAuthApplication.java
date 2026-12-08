package com.example.famaauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class FamaAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(FamaAuthApplication.class, args);
    }

}
