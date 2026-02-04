package com.bank.audit.service;

import com.bank.audit.model.AuditEvent;
import com.bank.audit.repository.AuditEventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditEventService {
    private final AuditEventRepository repository;

    public AuditEventService(AuditEventRepository repository) {
        this.repository = repository;
    }

    public AuditEvent create(AuditEvent entity) {
        return repository.save(entity);
    }

    public AuditEvent get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<AuditEvent> listByField(Long value) {
        return repository.findByActorId(value);
    }

    public AuditEvent update(Long id, AuditEvent entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
