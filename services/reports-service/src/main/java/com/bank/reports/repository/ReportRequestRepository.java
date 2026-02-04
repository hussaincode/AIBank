package com.bank.reports.repository;

import com.bank.reports.model.ReportRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRequestRepository extends JpaRepository<ReportRequest, Long> {
    List<ReportRequest> findByUserId(Long userId);
}
