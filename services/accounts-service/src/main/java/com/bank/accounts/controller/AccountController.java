package com.bank.accounts.controller;

import com.bank.accounts.model.Account;
import com.bank.accounts.service.AccountService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.math.BigDecimal;

@RestController
@RequestMapping("/accounts")
public class AccountController {
    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping
    public Account create(@RequestBody Account entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public Account get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<Account> list(@RequestParam Long userId) {
        return service.listByField(userId);
    }

    @PostMapping("/{id}/debit")
    public Account debit(@PathVariable Long id, @RequestBody AmountRequest request) {
        return service.debit(id, request.getAmount());
    }

    @PostMapping("/{id}/credit")
    public Account credit(@PathVariable Long id, @RequestBody AmountRequest request) {
        return service.credit(id, request.getAmount());
    }


    @PutMapping("/{id}")
    public Account update(@PathVariable Long id, @RequestBody Account entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
