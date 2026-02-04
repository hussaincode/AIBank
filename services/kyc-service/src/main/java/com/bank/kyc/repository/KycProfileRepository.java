package com.bank.kyc.repository;

import com.bank.kyc.model.KycProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KycProfileRepository extends JpaRepository<KycProfile, Long> {
    List<KycProfile> findByUserId(Long userId);
}
