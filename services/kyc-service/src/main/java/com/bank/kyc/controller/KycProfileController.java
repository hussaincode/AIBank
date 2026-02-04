package com.bank.kyc.controller;

import com.bank.kyc.model.KycProfile;
import com.bank.kyc.service.KycProfileService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/kyc")
public class KycProfileController {
    private final KycProfileService service;

    public KycProfileController(KycProfileService service) {
        this.service = service;
    }

    @PostMapping
    public KycProfile create(@RequestBody KycProfile entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public KycProfile get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<KycProfile> list(@RequestParam Long userId) {
        return service.listByField(userId);
    }

    @PutMapping("/{id}")
    public KycProfile update(@PathVariable Long id, @RequestBody KycProfile entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
