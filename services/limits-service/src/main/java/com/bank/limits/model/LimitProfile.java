package com.bank.limits.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "limits")
public class LimitProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long accountId;
    private java.math.BigDecimal dailyLimit;
    private java.math.BigDecimal monthlyLimit;
    private String currency;
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public java.math.BigDecimal getDailyLimit() { return dailyLimit; }
    public void setDailyLimit(java.math.BigDecimal dailyLimit) { this.dailyLimit = dailyLimit; }
    public java.math.BigDecimal getMonthlyLimit() { return monthlyLimit; }
    public void setMonthlyLimit(java.math.BigDecimal monthlyLimit) { this.monthlyLimit = monthlyLimit; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
