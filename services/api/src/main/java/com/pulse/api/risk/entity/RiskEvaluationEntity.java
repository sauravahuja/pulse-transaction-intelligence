package com.pulse.api.risk.entity;

import com.pulse.api.transaction.domain.RiskLevel;
import com.pulse.api.transaction.entity.TransactionEntity;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "risk_evaluations")
public class RiskEvaluationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", unique = false)
    private TransactionEntity transaction;

    @Column(name = "risk_score", nullable = false)
    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 20)
    private RiskLevel riskLevel;

    @Column(name = "engine_version", nullable = false, length = 30)
    private String engineVersion;

    @Column(name = "evaluated_at", nullable = false, updatable = false)
    private Instant evaluatedAt;

    protected RiskEvaluationEntity() {
    }

    public RiskEvaluationEntity(TransactionEntity transaction, Integer riskScore, RiskLevel riskLevel, String engineVersion) {
        this.transaction = transaction;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.engineVersion = engineVersion;
    }

    @PrePersist
    protected void onCreate() {
        this.evaluatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public TransactionEntity getTransaction() {
        return transaction;
    }

    public Integer getRiskScore() {
        return riskScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public String getEngineVersion() {
        return engineVersion;
    }

    public Instant getEvaluatedAt() {
        return evaluatedAt;
    }
}
