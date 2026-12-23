package com.example.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// T) for beans
@SpringBootApplication
public class    OrderApplication {

    public static void main(String[] args) {
        // Creates the Spring container and starts the embedded web server
        SpringApplication.run(OrderApplication.class, args);
    }
}
