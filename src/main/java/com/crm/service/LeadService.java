package com.crm.service;

import com.crm.entity.Lead;
import com.crm.repository.LeadRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeadService {

    private final LeadRepository repository;

    public LeadService(LeadRepository repository) {
        this.repository = repository;
    }

    public List<Lead> getAll() {
        return repository.findAll();
    }

    public Lead getById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public Lead save(Lead lead) {
        Lead saved = repository.save(lead);
        System.out.println("📊 LeadService.save() - ID: " + saved.getId() + ", Status: [" + saved.getStatus() + "]");
        return saved;
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
