package com.bank.analytics.repository;

import com.bank.analytics.model.AggregateMetric;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AggregateMetricRepository extends JpaRepository<AggregateMetric, String> {
}
