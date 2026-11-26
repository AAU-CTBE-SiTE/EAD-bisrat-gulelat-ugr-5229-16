package com.example.customer.repository;

import com.example.customer.model.Customer;
import org.springframework.data.mongodb.repository.MongoRepository;

// <Customer, String> means: it manages Customer documents whose ID type is String.
// Spring Data creates the implementation when the application starts, which
// gives us save, findAll, findById, existsById and deleteById.
public interface CustomerRepository extends MongoRepository<Customer, String> {
}
