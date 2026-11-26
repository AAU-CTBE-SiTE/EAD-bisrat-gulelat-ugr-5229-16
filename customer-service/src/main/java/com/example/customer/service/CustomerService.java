package com.example.customer.service;

import com.example.customer.model.Customer;
import com.example.customer.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service // A Spring bean that holds the business logic
public class CustomerService {

    private final CustomerRepository customerRepository;

    // Constructor injection: Spring passes in the repository bean
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(Customer customer) {
        customer.setId(null); // ignore any client ID, so MongoDB generates a new one
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(String id) {
        // findById returns an Optional: it either holds a customer or is empty.
        // If it is empty, we throw an exception that Spring turns into HTTP 404.
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found with id " + id));
    }

    public Customer updateCustomer(String id, Customer newDetails) {
        Customer existing = getCustomerById(id); // throws 404 if it does not exist
        existing.setName(newDetails.getName());
        existing.setEmail(newDetails.getEmail());
        return customerRepository.save(existing); // same ID, so save() replaces the document
    }

    public void deleteCustomer(String id) {
        Customer existing = getCustomerById(id); // throws 404 if it does not exist
        customerRepository.delete(existing);
    }
}
