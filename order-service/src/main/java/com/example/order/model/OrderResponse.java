package com.example.order.model;

public record OrderResponse(Long orderId, Integer quantity,
                            CustomerResponse customer, ProductResponse product) {
}
