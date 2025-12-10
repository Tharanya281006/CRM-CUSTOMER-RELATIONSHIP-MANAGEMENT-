package com.crm.service;

import com.crm.entity.Customer;
import com.crm.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<Customer> getAll() {
        return repository.findAll();
    }

    public Customer getById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public void save(Customer customer) {
        repository.save(customer);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<Customer> searchByNameOrEmail(String search) {
        return repository.searchByNameOrEmail(search);
    }
}
