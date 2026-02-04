package com.bank.fraud.service;

import com.bank.fraud.model.FraudCase;
import com.bank.fraud.repository.FraudCaseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FraudCaseService {
    private final FraudCaseRepository repository;

    public FraudCaseService(FraudCaseRepository repository) {
        this.repository = repository;
    }

    public FraudCase create(FraudCase entity) {
        return repository.save(entity);
    }

    public FraudCase get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<FraudCase> listByField(String value) {
        return repository.findByTransactionId(value);
    }

    public FraudCase update(Long id, FraudCase entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
