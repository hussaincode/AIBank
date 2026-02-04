package com.bank.payments.service;

import com.bank.payments.client.AccountsClient;
import com.bank.payments.client.LedgerClient;
import com.bank.payments.dto.AmountRequest;
import com.bank.payments.dto.LedgerEntryRequest;
import com.bank.payments.model.PaymentSaga;
import com.bank.payments.model.Transfer;
import com.bank.payments.repository.TransferRepository;
import com.bank.payments.security.JwtService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PaymentSagaProcessor {
    private final PaymentSagaService sagaService;
    private final TransferRepository transferRepository;
    private final AccountsClient accountsClient;
    private final LedgerClient ledgerClient;
    private final JwtService jwtService;

    public PaymentSagaProcessor(PaymentSagaService sagaService,
                                TransferRepository transferRepository,
                                AccountsClient accountsClient,
                                LedgerClient ledgerClient,
                                JwtService jwtService) {
        this.sagaService = sagaService;
        this.transferRepository = transferRepository;
        this.accountsClient = accountsClient;
        this.ledgerClient = ledgerClient;
        this.jwtService = jwtService;
    }

    @Scheduled(fixedDelayString = "${saga.poll-ms:3000}")
    public void process() {
        for (PaymentSaga saga : sagaService.pendingBatch()) {
            try {
                Transfer transfer = transferRepository.findById(saga.getTransferId()).orElseThrow();
                String token = jwtService.serviceToken();

                AmountRequest amount = new AmountRequest();
                amount.setAmount(transfer.getAmount());

                // Step 1: debit
                accountsClient.debit(transfer.getFromAccountId(), amount, token);
                ledgerClient.createEntry(ledger(transfer.getFromAccountId(), transfer.getAmount(), "DEBIT", transfer), token);

                // Step 2: credit
                accountsClient.credit(transfer.getToAccountId(), amount, token);
                ledgerClient.createEntry(ledger(transfer.getToAccountId(), transfer.getAmount(), "CREDIT", transfer), token);

                transfer.setStatus("SUCCESS");
                transferRepository.save(transfer);

                saga.setState("DONE");
            } catch (Exception ex) {
                // compensation: if debit happened but credit failed, attempt credit back
                try {
                    Transfer transfer = transferRepository.findById(saga.getTransferId()).orElseThrow();
                    String token = jwtService.serviceToken();
                    AmountRequest amount = new AmountRequest();
                    amount.setAmount(transfer.getAmount());

                    accountsClient.credit(transfer.getFromAccountId(), amount, token);
                    ledgerClient.createEntry(ledger(transfer.getFromAccountId(), transfer.getAmount(), "CREDIT", transfer), token);
                } catch (Exception ignore) {
                }

                saga.setAttempts((saga.getAttempts() == null ? 0 : saga.getAttempts()) + 1);
                if (saga.getAttempts() >= 5) {
                    saga.setState("FAILED");
                }
            }
            sagaService.save(saga);
        }
    }

    private LedgerEntryRequest ledger(Long accountId, java.math.BigDecimal amount, String direction, Transfer transfer) {
        LedgerEntryRequest entry = new LedgerEntryRequest();
        entry.setAccountId(accountId);
        entry.setAmount(amount);
        entry.setDirection(direction);
        entry.setType("TRANSFER");
        entry.setReferenceId("transfer-" + transfer.getId());
        return entry;
    }
}
