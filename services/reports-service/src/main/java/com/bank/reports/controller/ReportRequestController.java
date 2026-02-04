package com.bank.reports.controller;

import com.bank.reports.model.ReportRequest;
import com.bank.reports.service.ReportRequestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reports")
public class ReportRequestController {
    private final ReportRequestService service;

    public ReportRequestController(ReportRequestService service) {
        this.service = service;
    }

    @PostMapping
    public ReportRequest create(@RequestBody ReportRequest entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public ReportRequest get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<ReportRequest> list(@RequestParam Long userId) {
        return service.listByField(userId);
    }

    @PutMapping("/{id}")
    public ReportRequest update(@PathVariable Long id, @RequestBody ReportRequest entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
