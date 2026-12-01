package com.pulse.api.investigation.entity;

import com.pulse.api.investigation.domain.InvestigationStatus;
import com.pulse.api.transaction.entity.TransactionEntity;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transaction_investigations")
public class TransactionInvestigationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", nullable = false, unique = true)
    private TransactionEntity transaction;

    @Enumerated(EnumType.STRING)
    @Column(name = "investigation_status", nullable = false, length = 30)
    private InvestigationStatus investigationStatus;

    @Column(name = "assigned_to", length = 100)
    private String assignedTo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TransactionInvestigationEntity() {}

    public TransactionInvestigationEntity(TransactionEntity transaction) {
        this.transaction = transaction;
        this.investigationStatus = InvestigationStatus.OPEN;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public TransactionEntity getTransaction() {
        return transaction;
    }

    public InvestigationStatus getInvestigationStatus() {
        return investigationStatus;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void changeStatus(InvestigationStatus newStatus){
        this.investigationStatus = newStatus;
    }

    public void assignTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }
}