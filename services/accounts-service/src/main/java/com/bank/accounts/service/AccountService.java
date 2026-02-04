package com.bank.accounts.service;

import com.bank.accounts.model.Account;
import com.bank.accounts.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

import java.util.List;

@Service
public class AccountService {
    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    public Account create(Account entity) {
        return repository.save(entity);
    }

    public Account get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<Account> listByField(Long value) {
        return repository.findByUserId(value);
    }

    @Transactional
    public Account debit(Long accountId, BigDecimal amount) {
        var account = repository.findById(accountId).orElseThrow();
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        account.setBalance(account.getBalance().subtract(amount));
        return repository.save(account);
    }

    @Transactional
    public Account credit(Long accountId, BigDecimal amount) {
        var account = repository.findById(accountId).orElseThrow();
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        account.setBalance(account.getBalance().add(amount));
        return repository.save(account);
    }

    public Account update(Long id, Account entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
