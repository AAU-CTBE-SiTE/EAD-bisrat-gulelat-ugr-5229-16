package com.example.order.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration // This class defines beans for the Spring container
public class RestClientConfig {

    @Bean // Spring calls this method once and keeps the returned object as a bean
    public RestClient customerRestClient(
            RestClient.Builder builder, // prepared by Spring Boot (includes JSON support and timeouts)
            @Value("${customer.service.url}") String customerServiceUrl) { // read from application.properties
        return builder
                .baseUrl(customerServiceUrl) // later requests only need the path, e.g. /api/customers/{id}
                .build();
    }
}
