package com.pulse.api.investigation.entity;

import com.pulse.api.investigation.domain.InvestigationAction;
import com.pulse.api.investigation.domain.InvestigationStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "investigation_history")
public class InvestigationHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "investigation_id", nullable = false)
    private TransactionInvestigationEntity investigation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InvestigationAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 30)
    private InvestigationStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", length = 30)
    private InvestigationStatus newStatus;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "performed_by", nullable = false, length = 100)
    private String performedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected InvestigationHistoryEntity() {}

    public InvestigationHistoryEntity(
            TransactionInvestigationEntity investigation,
            InvestigationAction action,
            InvestigationStatus previousStatus,
            InvestigationStatus newStatus,
            String note,
            String performedBy
    ) {
        this.investigation = investigation;
        this.action = action;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.note = note;
        this.performedBy = performedBy;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public TransactionInvestigationEntity getInvestigation() {
        return investigation;
    }

    public InvestigationAction getAction() {
        return action;
    }

    public InvestigationStatus getPreviousStatus() {
        return previousStatus;
    }

    public InvestigationStatus getNewStatus() {
        return newStatus;
    }

    public String getNote() {
        return note;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}