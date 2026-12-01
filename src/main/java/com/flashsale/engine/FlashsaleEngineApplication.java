package com.flashsale.engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FlashsaleEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlashsaleEngineApplication.class, args);
    }
}