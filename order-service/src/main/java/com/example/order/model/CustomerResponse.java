package com.example.order.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// The customer JSON that Customer Service sends back, converted into a Java object.
// It is not an entity: Order Service never saves it in a database.
@Data
@NoArgsConstructor // needed to create the object while reading JSON
@AllArgsConstructor
public class CustomerResponse {

    private String id;
    private String name;
    private String email;
}
