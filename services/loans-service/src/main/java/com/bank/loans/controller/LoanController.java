package com.bank.loans.controller;

import com.bank.loans.model.Loan;
import com.bank.loans.service.LoanService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {
    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping
    public Loan create(@RequestBody Loan entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public Loan get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<Loan> list(@RequestParam Long userId) {
        return service.listByField(userId);
    }

    @PutMapping("/{id}")
    public Loan update(@PathVariable Long id, @RequestBody Loan entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
