package com.bank.payments.service;

import com.bank.payments.model.OutboxEvent;
import com.bank.payments.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OutboxService {
    private final OutboxEventRepository repository;

    public OutboxService(OutboxEventRepository repository) {
        this.repository = repository;
    }

    public OutboxEvent create(OutboxEvent event) {
        return repository.save(event);
    }

    public List<OutboxEvent> pendingBatch() {
        return repository.findTop50ByStatusOrderByCreatedAtAsc("PENDING");
    }

    public OutboxEvent save(OutboxEvent event) {
        return repository.save(event);
    }
}
