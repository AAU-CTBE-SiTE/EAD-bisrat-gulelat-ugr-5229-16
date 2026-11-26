package com.example.customer.controller;

import com.example.customer.model.Customer;
import com.example.customer.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController                    // Handles web requests; return values become JSON
@RequestMapping("/api/customers")  // Common start of every URL in this class
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping                          // POST /api/customers
    @ResponseStatus(HttpStatus.CREATED)   // success returns 201 instead of 200
    public Customer createCustomer(@RequestBody Customer customer) { // JSON -> Java object
        return customerService.createCustomer(customer);
    }

    @GetMapping                           // GET /api/customers
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/{id}")                  // GET /api/customers/{id}
    public Customer getCustomerById(@PathVariable String id) { // takes {id} from the URL
        return customerService.getCustomerById(id);
    }

    @PutMapping("/{id}")                  // PUT /api/customers/{id}
    public Customer updateCustomer(@PathVariable String id, @RequestBody Customer customer) {
        return customerService.updateCustomer(id, customer);
    }

    @DeleteMapping("/{id}")               // DELETE /api/customers/{id}
    @ResponseStatus(HttpStatus.NO_CONTENT) // success returns 204 with no body
    public void deleteCustomer(@PathVariable String id) {
        customerService.deleteCustomer(id);
    }
}
