package com.bank.audit.controller;

import com.bank.audit.model.AuditEvent;
import com.bank.audit.service.AuditEventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audit")
public class AuditEventController {
    private final AuditEventService service;

    public AuditEventController(AuditEventService service) {
        this.service = service;
    }

    @PostMapping
    public AuditEvent create(@RequestBody AuditEvent entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public AuditEvent get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<AuditEvent> list(@RequestParam Long actorId) {
        return service.listByField(actorId);
    }

    @PutMapping("/{id}")
    public AuditEvent update(@PathVariable Long id, @RequestBody AuditEvent entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
