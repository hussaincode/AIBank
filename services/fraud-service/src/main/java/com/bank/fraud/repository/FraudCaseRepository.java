package com.bank.fraud.repository;

import com.bank.fraud.model.FraudCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FraudCaseRepository extends JpaRepository<FraudCase, Long> {
    List<FraudCase> findByTransactionId(String transactionId);
}
