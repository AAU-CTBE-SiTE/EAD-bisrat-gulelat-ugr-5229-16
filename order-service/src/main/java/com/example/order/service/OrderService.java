package com.example.order.service;

import com.example.order.client.CatalogClient;
import com.example.order.model.CustomerResponse;
import com.example.order.model.Order;
import com.example.order.model.OrderResponse;
import com.example.order.model.ProductResponse;
import com.example.order.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final CatalogClient catalog;

    public OrderService(OrderRepository repository, CatalogClient catalog) {
        this.repository = repository;
        this.catalog = catalog;
    }

    public OrderResponse create(Order order) {
        order.setId(null);
        return validateAndSave(order);
    }

    public List<OrderResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public OrderResponse findById(Long id) {
        return toResponse(findOrder(id));
    }

    public List<OrderResponse> findByCustomerId(Long customerId) {
        if (catalog.findCustomer(customerId) == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Customer not found with id " + customerId);
        }
        return repository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    public OrderResponse update(Long id, Order details) {
        Order existing = findOrder(id);
        existing.setCustomerId(details.getCustomerId());
        existing.setProductId(details.getProductId());
        existing.setQuantity(details.getQuantity());
        return validateAndSave(existing);
    }

    public void delete(Long id) {
        repository.delete(findOrder(id));
    }

    private Order findOrder(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found with id " + id));
    }

    private OrderResponse validateAndSave(Order order) {
        if (order.getCustomerId() == null || order.getProductId() == null
                || order.getQuantity() == null || order.getQuantity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "customerId, productId and a positive quantity are required");
        }
        CustomerResponse customer = catalog.findCustomer(order.getCustomerId());
        if (customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer does not exist with id " + order.getCustomerId());
        }
        ProductResponse product = catalog.findProduct(order.getProductId());
        if (product == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Product does not exist with id " + order.getProductId());
        }
        Order saved = repository.save(order);
        return new OrderResponse(saved.getId(), saved.getQuantity(), customer, product);
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(order.getId(), order.getQuantity(),
                catalog.findCustomer(order.getCustomerId()),
                catalog.findProduct(order.getProductId()));
    }
}
