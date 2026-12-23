package com.example.order.service;

import com.example.order.model.CustomerOrdersResponse;
import com.example.order.model.CustomerResponse;
import com.example.order.model.Order;
import com.example.order.model.OrderResponse;
import com.example.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository; // talks to MySQL
    private final RestClient restClient;           // talks to Customer Service

    // Constructor injection: Spring passes in both beans
    public OrderService(OrderRepository orderRepository, RestClient restClient) {
        this.orderRepository = orderRepository;
        this.restClient = restClient;
    }

    public OrderResponse createOrder(Order order) {
        // Check the customer first. If this throws, save() below never runs.
        CustomerResponse customer = requireValidCustomer(order.getCustomerId());
        order.setId(null); // ignore any client ID, so an existing order is not overwritten
        Order saved = orderRepository.save(order);
        return toResponse(saved, customer);
    }

    public List<OrderResponse> getAllOrders() {
        List<OrderResponse> responses = new ArrayList<>();
        for (Order order : orderRepository.findAll()) {
            // One HTTP call per order: fine for a small lab, too slow for a large system
            responses.add(toResponse(order, fetchCustomer(order.getCustomerId())));
        }
        return responses;
    }

    public OrderResponse getOrderById(Long id) {
        Order order = findOrder(id);
        return toResponse(order, fetchCustomer(order.getCustomerId()));
    }

    public CustomerOrdersResponse getOrdersByCustomerId(String customerId) {
        CustomerResponse customer = fetchCustomer(customerId);
        if (customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Customer not found with id " + customerId);
        }
        // This searches only MySQL. The list is empty if the customer has no orders.
        return new CustomerOrdersResponse(customer, orderRepository.findByCustomerId(customerId));
    }

    public OrderResponse updateOrder(Long id, Order newDetails) {
        Order existing = findOrder(id); // 404 if the order does not exist
        // Check the customer before changing anything
        CustomerResponse customer = requireValidCustomer(newDetails.getCustomerId());
        existing.setCustomerId(newDetails.getCustomerId());
        existing.setProductName(newDetails.getProductName());
        existing.setQuantity(newDetails.getQuantity());
        existing.setPrice(newDetails.getPrice());
        return toResponse(orderRepository.save(existing), customer);
    }

    // Deleting uses only MySQL; Customer Service is not called
    public void deleteOrder(Long id) {
        orderRepository.delete(findOrder(id));
    }

    // ---------- private helper methods ----------

    // Returns the order, or stops with HTTP 404 if it does not exist
    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found with id " + id));
    }

    // Used before saving: the customer must exist, otherwise HTTP 400
    private CustomerResponse requireValidCustomer(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required");
        }
        CustomerResponse customer = fetchCustomer(customerId);
        if (customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer does not exist with id " + customerId);
        }
        return customer;
    }

    // Asks Customer Service for a customer.
    // Found -> the customer. 404 -> null. Any other problem -> HTTP 503.
    private CustomerResponse fetchCustomer(String customerId) {
        log.info("Calling Customer Service: GET /api/customers/{}", customerId);
        try {
            CustomerResponse customer = restClient.get()      // an HTTP GET request
                    .uri("/api/customers/{id}", customerId)   // {id} is replaced safely
                    .retrieve()                               // send it; 4xx and 5xx throw exceptions
                    .body(CustomerResponse.class);            // convert the JSON into a Java object
            if (customer == null) { // a success status with no data is not a usable answer
                throw unavailable();
            }
            return customer;
        } catch (HttpClientErrorException.NotFound ex) { // Customer Service answered 404
            return null;
        } catch (RestClientException ex) { // cannot connect, timeout, 5xx or another bad response
            log.warn("Customer Service call failed: {}", ex.getMessage());
            throw unavailable();
        }
    }

    private ResponseStatusException unavailable() {
        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE, "Customer Service is unavailable");
    }

    // Combines a stored order with the customer into the response object
    private OrderResponse toResponse(Order order, CustomerResponse customer) {
        return new OrderResponse(order.getId(), order.getProductName(),
                order.getQuantity(), order.getPrice(), customer);
    }
}
