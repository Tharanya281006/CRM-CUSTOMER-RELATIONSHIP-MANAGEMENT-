package com.crm.service;

import com.crm.entity.Sale;
import com.crm.repository.SaleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SaleService {

    private final SaleRepository repository;

    public SaleService(SaleRepository repository) {
        this.repository = repository;
    }

    public List<Sale> getAll() {
        return repository.findAll();
    }

    public Sale getById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public void save(Sale sale) {
        repository.save(sale);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
