package com.shooter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.shooter.client.api")
public class ShooterApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShooterApplication.class, args);
    }
}
