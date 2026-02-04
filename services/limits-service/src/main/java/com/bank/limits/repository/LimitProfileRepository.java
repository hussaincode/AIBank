package com.bank.limits.repository;

import com.bank.limits.model.LimitProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LimitProfileRepository extends JpaRepository<LimitProfile, Long> {
    List<LimitProfile> findByAccountId(Long accountId);
}
