package com.example.ai.data;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderDataRepository {

    private final JdbcClient jdbc;

    public OrderDataRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Customer> findCustomers() {
        return jdbc.sql("SELECT id, name FROM customers ORDER BY id")
                .query(Customer.class)
                .list();
    }

    public List<OrderLine> findOrderLines() {
        return jdbc.sql("""
                        SELECT o.customer_id, p.name AS product, o.quantity
                        FROM orders o JOIN products p ON p.id = o.product_id
                        ORDER BY o.id
                        """)
                .query(OrderLine.class)
                .list();
    }
}
