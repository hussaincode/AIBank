package com.bank.payments.service;

import com.bank.payments.client.AccountsClient;
import com.bank.payments.client.LedgerClient;
import com.bank.payments.dto.AmountRequest;
import com.bank.payments.dto.LedgerEntryRequest;
import com.bank.payments.dto.TransferRequest;
import com.bank.payments.model.Transfer;
import com.bank.payments.repository.TransferRepository;
import com.bank.payments.security.JwtService;
import com.bank.payments.model.OutboxEvent;
import com.bank.payments.service.OutboxService;
import com.bank.payments.service.PaymentSagaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransferService {
    private final TransferRepository repository;
    private final AccountsClient accountsClient;
    private final LedgerClient ledgerClient;
    private final JwtService jwtService;
    private final OutboxService outboxService;
    private final PaymentSagaService sagaService;

    public TransferService(TransferRepository repository,
                           AccountsClient accountsClient,
                           LedgerClient ledgerClient,
                           JwtService jwtService,
                           OutboxService outboxService,
                           PaymentSagaService sagaService) {
        this.repository = repository;
        this.accountsClient = accountsClient;
        this.ledgerClient = ledgerClient;
        this.jwtService = jwtService;
        this.outboxService = outboxService;
        this.sagaService = sagaService;
    }

    @Transactional
    public Transfer create(TransferRequest request) {
        Transfer transfer = new Transfer();
        transfer.setFromAccountId(request.getFromAccountId());
        transfer.setToAccountId(request.getToAccountId());
        transfer.setAmount(request.getAmount());
        transfer.setStatus("PENDING");
        transfer = repository.save(transfer);

        OutboxEvent event = new OutboxEvent();
        event.setAggregateType("TRANSFER");
        event.setAggregateId(String.valueOf(transfer.getId()));
        event.setEventType("TRANSFER_CREATED");
        event.setPayload("{"transferId":" + transfer.getId() + "}");
        event.setStatus("PENDING");
        event.setAttempts(0);
        outboxService.create(event);

        // Saga processor will orchestrate debit/credit/ledger asynchronously
        sagaService.create(transfer.getId());

        return repository.save(transfer);
    }

    public Transfer get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<Transfer> listByField(Long value) {
        return repository.findByFromAccountId(value);
    }

    public Transfer update(Long id, Transfer entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
