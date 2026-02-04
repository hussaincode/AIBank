package com.bank.limits.controller;

import com.bank.limits.model.LimitProfile;
import com.bank.limits.service.LimitProfileService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/limits")
public class LimitProfileController {
    private final LimitProfileService service;

    public LimitProfileController(LimitProfileService service) {
        this.service = service;
    }

    @PostMapping
    public LimitProfile create(@RequestBody LimitProfile entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public LimitProfile get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<LimitProfile> list(@RequestParam Long accountId) {
        return service.listByField(accountId);
    }

    @PutMapping("/{id}")
    public LimitProfile update(@PathVariable Long id, @RequestBody LimitProfile entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
