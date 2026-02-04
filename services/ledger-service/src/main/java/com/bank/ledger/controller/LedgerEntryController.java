package com.bank.ledger.controller;

import com.bank.ledger.model.LedgerEntry;
import com.bank.ledger.service.LedgerEntryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ledger")
public class LedgerEntryController {
    private final LedgerEntryService service;

    public LedgerEntryController(LedgerEntryService service) {
        this.service = service;
    }

    @PostMapping
    public LedgerEntry create(@RequestBody LedgerEntry entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public LedgerEntry get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<LedgerEntry> list(@RequestParam Long accountId) {
        return service.listByField(accountId);
    }

    @PutMapping("/{id}")
    public LedgerEntry update(@PathVariable Long id, @RequestBody LedgerEntry entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
