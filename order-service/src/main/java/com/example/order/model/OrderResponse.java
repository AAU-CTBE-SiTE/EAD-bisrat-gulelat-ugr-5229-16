package com.example.order.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// What the client receives: order details (from MySQL) plus the customer (from Customer Service).
// It is not an entity, so no table is created for it.
@Data
@NoArgsConstructor
@AllArgsConstructor // creates a constructor taking the fields in the order written below
public class OrderResponse {

    private Long orderId;
    private String productName;
    private Integer quantity;
    private BigDecimal price;
    private CustomerResponse customer; // null if the customer has been deleted
}
