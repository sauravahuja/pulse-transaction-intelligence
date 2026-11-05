package com.pulse.api.transaction.entity;

import com.pulse.api.transaction.domain.IngestionSource;
import com.pulse.api.transaction.domain.RiskLevel;
import com.pulse.api.transaction.domain.TransactionStatus;
import com.pulse.api.transaction.domain.TransactionType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class TransactionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(
            name = "transaction_reference",
            nullable = false,
            unique = true,
            length = 100
    )
    private String transactionReference;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 30)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", length = 20)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "ingestion_source", nullable = false, length = 20)
    private IngestionSource ingestionSource;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Needed By JPA
    protected TransactionEntity() {
    }

    public TransactionEntity(
            String transactionReference,
            UUID accountId,
            BigDecimal amount,
            String currency,
            TransactionType transactionType
    ) {
        this.transactionReference = transactionReference;
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
        this.transactionType = transactionType;
        this.status = TransactionStatus.RECEIVED;
        this.ingestionSource = IngestionSource.REST_API;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public IngestionSource getIngestionSource() {
        return ingestionSource;
    }

    public UUID getId() {
        return id;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void applyRiskAssessment(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;

        if (riskLevel == RiskLevel.HIGH || riskLevel == RiskLevel.CRITICAL) {
            this.status = TransactionStatus.FLAGGED;
        } else {
            this.status = TransactionStatus.APPROVED;
        }
    }
}
