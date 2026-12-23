package com.example.order.repository;

import com.example.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// <Order, Long> means: it manages Order entities whose ID type is Long
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Derived query: Spring Data reads the method name and builds the query,
    // roughly: SELECT * FROM orders WHERE customer_id = ?
    List<Order> findByCustomerId(String customerId);
}
