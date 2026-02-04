package com.bank.payments.service;

import com.bank.payments.model.PaymentSaga;
import com.bank.payments.repository.PaymentSagaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentSagaService {
    private final PaymentSagaRepository repository;

    public PaymentSagaService(PaymentSagaRepository repository) {
        this.repository = repository;
    }

    public PaymentSaga create(Long transferId) {
        PaymentSaga saga = new PaymentSaga();
        saga.setTransferId(transferId);
        saga.setState("PENDING");
        saga.setAttempts(0);
        return repository.save(saga);
    }

    public List<PaymentSaga> pendingBatch() {
        return repository.findTop50ByStateOrderByUpdatedAtAsc("PENDING");
    }

    public PaymentSaga save(PaymentSaga saga) {
        return repository.save(saga);
    }
}
