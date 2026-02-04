package com.bank.payments.controller;

import com.bank.payments.dto.TransferRequest;
import com.bank.payments.model.Transfer;
import com.bank.payments.service.TransferService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class TransferController {
    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping
    public Transfer create(@RequestBody TransferRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    public Transfer get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<Transfer> list(@RequestParam Long fromAccountId) {
        return service.listByField(fromAccountId);
    }

    @PutMapping("/{id}")
    public Transfer update(@PathVariable Long id, @RequestBody Transfer entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
