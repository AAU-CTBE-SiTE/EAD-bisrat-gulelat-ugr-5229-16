package com.example.order.client;

import com.example.order.model.CustomerResponse;
import com.example.order.model.ProductResponse;
import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CatalogClient {

    private final RestClient restClient;

    // The interceptor is added here, not through a @LoadBalanced builder bean,
    // so that the Eureka client's own HTTP calls are not load balanced.
    public CatalogClient(RestClient.Builder builder, LoadBalancerInterceptor loadBalancer) {
        this.restClient = builder.requestInterceptor(loadBalancer).build();
    }

    public CustomerResponse findCustomer(Long id) {
        return get("http://customer-service/api/customers/{id}", id, CustomerResponse.class);
    }

    public ProductResponse findProduct(Long id) {
        return get("http://product-service/api/products/{id}", id, ProductResponse.class);
    }

    private <T> T get(String url, Long id, Class<T> type) {
        try {
            return restClient.get().uri(url, id).retrieve().body(type);
        } catch (HttpClientErrorException.NotFound ex) {
            return null;
        } catch (RestClientException | IllegalStateException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "A required service is unavailable");
        }
    }
}
