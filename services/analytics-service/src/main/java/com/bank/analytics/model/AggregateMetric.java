package com.bank.analytics.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "aggregate_metrics")
public class AggregateMetric {
    @Id
    private String metricKey;

    private Double metricValue;
    private Instant updatedAt = Instant.now();

    public String getMetricKey() { return metricKey; }
    public void setMetricKey(String metricKey) { this.metricKey = metricKey; }
    public Double getMetricValue() { return metricValue; }
    public void setMetricValue(Double metricValue) { this.metricValue = metricValue; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
