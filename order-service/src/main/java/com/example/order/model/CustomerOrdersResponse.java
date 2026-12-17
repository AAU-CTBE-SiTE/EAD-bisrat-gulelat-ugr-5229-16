package com.example.order.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// One customer together with all of their orders (the "one-to-many" view).
// It is only a response object, not a database relationship.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerOrdersResponse {

    private CustomerResponse customer; // one customer
    private List<Order> orders;        // many orders (may be empty)
}
