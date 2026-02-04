package com.bank.kyc.service;

import com.bank.kyc.model.KycProfile;
import com.bank.kyc.repository.KycProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KycProfileService {
    private final KycProfileRepository repository;

    public KycProfileService(KycProfileRepository repository) {
        this.repository = repository;
    }

    public KycProfile create(KycProfile entity) {
        return repository.save(entity);
    }

    public KycProfile get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<KycProfile> listByField(Long value) {
        return repository.findByUserId(value);
    }

    public KycProfile update(Long id, KycProfile entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
