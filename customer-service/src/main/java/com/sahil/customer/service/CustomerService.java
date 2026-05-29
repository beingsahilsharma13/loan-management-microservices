package com.sahil.customer.service;

import com.sahil.customer.model.Customer;
import com.sahil.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;

    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new RuntimeException("Email already registered: " + customer.getEmail());
        }
        Customer saved = customerRepository.save(customer);
        log.info("New customer registered: {}", saved.getEmail());
        return saved;
    }

    // @Cacheable means: "check Redis first, if found return it, else go to DB and save in Redis"
    @Cacheable(value = "customers", key = "#id")
    public Customer getCustomerById(Long id) {
        log.info("Fetching customer {} from DB (not from cache)", id);
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + id));
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // @CacheEvict means: "remove this customer from Redis cache so it gets refreshed"
    @CacheEvict(value = "customers", key = "#id")
    public Customer updateCustomer(Long id, Customer updated) {
        Customer existing = getCustomerById(id);
        existing.setName(updated.getName());
        existing.setPhone(updated.getPhone());
        existing.setAddress(updated.getAddress());
        existing.setCreditScore(updated.getCreditScore());
        return customerRepository.save(existing);
    }

    @CacheEvict(value = "customers", key = "#id")
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
}
