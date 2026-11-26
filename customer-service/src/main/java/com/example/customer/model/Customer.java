package com.example.customer.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data                // Lombok: getters, setters, toString, equals and hashCode
@NoArgsConstructor   // Lombok: constructor with no arguments (used when reading JSON)
@AllArgsConstructor  // Lombok: constructor with all fields
@Document(collection = "customers") // Objects of this class are stored in the "customers" collection
public class Customer {

    @Id // Maps to MongoDB's "_id"; MongoDB support generates it when it is null
    private String id;

    private String name;

    private String email;
}
