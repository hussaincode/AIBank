package com.bank.ledger.service;

import com.bank.ledger.model.LedgerEntry;
import com.bank.ledger.repository.LedgerEntryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LedgerEntryService {
    private final LedgerEntryRepository repository;

    public LedgerEntryService(LedgerEntryRepository repository) {
        this.repository = repository;
    }

    public LedgerEntry create(LedgerEntry entity) {
        return repository.save(entity);
    }

    public LedgerEntry get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<LedgerEntry> listByField(Long value) {
        return repository.findByAccountId(value);
    }

    public LedgerEntry update(Long id, LedgerEntry entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
