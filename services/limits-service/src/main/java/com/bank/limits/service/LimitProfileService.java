package com.bank.limits.service;

import com.bank.limits.model.LimitProfile;
import com.bank.limits.repository.LimitProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LimitProfileService {
    private final LimitProfileRepository repository;

    public LimitProfileService(LimitProfileRepository repository) {
        this.repository = repository;
    }

    public LimitProfile create(LimitProfile entity) {
        return repository.save(entity);
    }

    public LimitProfile get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<LimitProfile> listByField(Long value) {
        return repository.findByAccountId(value);
    }

    public LimitProfile update(Long id, LimitProfile entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
