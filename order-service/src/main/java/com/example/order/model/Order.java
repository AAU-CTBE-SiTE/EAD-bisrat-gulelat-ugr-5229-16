package com.example.order.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data                   // Lombok: getters, setters, toString, equals and hashCode
@NoArgsConstructor      // JPA requires a no-argument constructor
@AllArgsConstructor
@Entity                 // A JPA class that is saved in a database table
@Table(name = "orders") // "order" is a reserved SQL word, so the table is "orders"
public class Order {

    @Id                                                 // primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL AUTO_INCREMENT creates it
    private Long id;

    // Only the ID of a customer in Customer Service. This is NOT a JPA relationship.
    // It is not unique, so many orders can hold the same customerId.
    @Column(name = "customer_id")
    private String customerId;

    @Column(name = "product_name")
    private String productName;

    private Integer quantity;

    // DECIMAL(10,2): up to 10 digits in total, 2 of them after the decimal point
    @Column(precision = 10, scale = 2)
    private BigDecimal price;
}
