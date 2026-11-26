package com.example.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Turns on auto-configuration and scans this package (and its sub-packages) for beans
@SpringBootApplication
public class CustomerApplication {

    public static void main(String[] args) {
        // Creates the Spring container and starts the embedded web server
        SpringApplication.run(CustomerApplication.class, args);
    }
}
