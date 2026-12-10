package com.example.ai.service;

import com.example.ai.data.Customer;
import com.example.ai.data.OrderDataRepository;
import com.example.ai.data.OrderLine;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

// Small local models count and join badly, so the database rows are turned into
// ready-made sentences and the model only has to pick the answer from them.
@Component
public class FactBuilder {

    private static final Pattern CUSTOMER_ID =
            Pattern.compile("customer\\D{0,10}?(\\d+)", Pattern.CASE_INSENSITIVE);

    private final OrderDataRepository repository;

    public FactBuilder(OrderDataRepository repository) {
        this.repository = repository;
    }

    public List<String> factsFor(String question) {
        List<Customer> customers = repository.findCustomers();
        List<OrderLine> lines = repository.findOrderLines();
        Matcher matcher = CUSTOMER_ID.matcher(question);
        if (matcher.find()) {
            long id = Long.parseLong(matcher.group(1));
            return customers.stream()
                    .filter(c -> c.id() == id)
                    .map(c -> describe(c, lines))
                    .toList();
        }

        String text = question.toLowerCase();
        List<String> productFacts = lines.stream()
                .map(OrderLine::product)
                .distinct()
                .filter(product -> text.contains(product.toLowerCase()))
                .map(product -> describe(product, customers, lines))
                .toList();
        if (!productFacts.isEmpty()) {
            return productFacts;
        }

        return customers.stream().map(c -> describe(c, lines)).toList();
    }

    private String describe(String product, List<Customer> customers, List<OrderLine> lines) {
        String buyers = customers.stream()
                .filter(c -> lines.stream()
                        .anyMatch(l -> l.customerId() == c.id() && l.product().equals(product)))
                .map(c -> "customer " + c.id() + " (" + c.name() + ")")
                .collect(Collectors.joining(" and "));
        return product + " has been ordered by " + buyers + ".";
    }

    private String describe(Customer customer, List<OrderLine> lines) {
        List<OrderLine> own = lines.stream()
                .filter(l -> l.customerId() == customer.id())
                .toList();
        String who = "Customer " + customer.id() + " (" + customer.name() + ")";
        if (own.isEmpty()) {
            return who + " has 0 orders.";
        }
        String items = own.stream()
                .map(l -> l.product() + " (quantity " + l.quantity() + ")")
                .collect(Collectors.joining(", "));
        return who + " has " + own.size() + (own.size() == 1 ? " order: " : " orders: ") + items + ".";
    }
}
