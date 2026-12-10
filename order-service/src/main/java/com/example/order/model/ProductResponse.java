package com.example.order.model;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, BigDecimal price) {
}
