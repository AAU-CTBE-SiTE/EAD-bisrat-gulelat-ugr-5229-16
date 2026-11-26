package com.example.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Turns on auto-configuration and scans this package (and its sub-packages) for beans
@SpringBootApplication
public class OrderApplication {

    public static void main(String[] args) {
        // Creates the Spring container and starts the embedded web server
        SpringApplication.run(OrderApplication.class, args);
    }
}
