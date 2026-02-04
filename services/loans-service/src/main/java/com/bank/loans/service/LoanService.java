package com.bank.loans.service;

import com.bank.loans.model.Loan;
import com.bank.loans.repository.LoanRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanService {
    private final LoanRepository repository;

    public LoanService(LoanRepository repository) {
        this.repository = repository;
    }

    public Loan create(Loan entity) {
        return repository.save(entity);
    }

    public Loan get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<Loan> listByField(Long value) {
        return repository.findByUserId(value);
    }

    public Loan update(Long id, Loan entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
