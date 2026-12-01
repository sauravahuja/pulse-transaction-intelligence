package com.pulse.api.investigation.specification;

import com.pulse.api.investigation.domain.InvestigationStatus;
import com.pulse.api.investigation.entity.TransactionInvestigationEntity;
import org.springframework.data.jpa.domain.Specification;

public final class InvestigationSpecification {
    private InvestigationSpecification() {
    }

    public static Specification<TransactionInvestigationEntity> hasStatus(InvestigationStatus investigationStatus) {
        return (root, query, criteriaBuilder) -> investigationStatus == null ? null : criteriaBuilder.equal(root.get("investigationStatus"), investigationStatus);
    }

    public static Specification<TransactionInvestigationEntity> assignedTo(String assignedTo) {
        return (root, query, criteriaBuilder) -> assignedTo == null ? null : criteriaBuilder.equal(root.get("assignedTo"), assignedTo);
    }
}
