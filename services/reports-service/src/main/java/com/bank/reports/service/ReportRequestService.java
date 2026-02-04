package com.bank.reports.service;

import com.bank.reports.model.ReportRequest;
import com.bank.reports.repository.ReportRequestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportRequestService {
    private final ReportRequestRepository repository;

    public ReportRequestService(ReportRequestRepository repository) {
        this.repository = repository;
    }

    public ReportRequest create(ReportRequest entity) {
        return repository.save(entity);
    }

    public ReportRequest get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<ReportRequest> listByField(Long value) {
        return repository.findByUserId(value);
    }

    public ReportRequest update(Long id, ReportRequest entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
