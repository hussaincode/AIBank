package com.bank.loans.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "loans")
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private java.math.BigDecimal principal;
    private java.math.BigDecimal rate;
    private Integer termMonths;
    private String status;
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public java.math.BigDecimal getPrincipal() { return principal; }
    public void setPrincipal(java.math.BigDecimal principal) { this.principal = principal; }
    public java.math.BigDecimal getRate() { return rate; }
    public void setRate(java.math.BigDecimal rate) { this.rate = rate; }
    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
