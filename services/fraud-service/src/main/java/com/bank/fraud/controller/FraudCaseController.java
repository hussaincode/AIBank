package com.bank.fraud.controller;

import com.bank.fraud.model.FraudCase;
import com.bank.fraud.service.FraudCaseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fraud")
public class FraudCaseController {
    private final FraudCaseService service;

    public FraudCaseController(FraudCaseService service) {
        this.service = service;
    }

    @PostMapping
    public FraudCase create(@RequestBody FraudCase entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public FraudCase get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<FraudCase> list(@RequestParam String transactionId) {
        return service.listByField(transactionId);
    }

    @PutMapping("/{id}")
    public FraudCase update(@PathVariable Long id, @RequestBody FraudCase entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
