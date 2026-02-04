package com.bank.payments.repository;

import com.bank.payments.model.PaymentSaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentSagaRepository extends JpaRepository<PaymentSaga, Long> {
    List<PaymentSaga> findTop50ByStateOrderByUpdatedAtAsc(String state);
}
