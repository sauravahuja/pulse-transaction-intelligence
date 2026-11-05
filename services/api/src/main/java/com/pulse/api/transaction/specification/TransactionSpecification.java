package com.pulse.api.transaction.specification;

import com.pulse.api.transaction.domain.RiskLevel;
import com.pulse.api.transaction.domain.TransactionStatus;
import com.pulse.api.transaction.domain.TransactionType;
import com.pulse.api.transaction.entity.TransactionEntity;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.UUID;

public class TransactionSpecification {

    private TransactionSpecification() {
    }

    public static Specification<TransactionEntity> hasAccountId(UUID accountId) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("accountId"), accountId));
    }

    public static Specification<TransactionEntity> hasStatus(TransactionStatus transactionStatus) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), transactionStatus));
    }

    public static Specification<TransactionEntity> hasTransactionType(TransactionType transactionType) {
        return (((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("transactionType"), transactionType)));
    }

    public static Specification<TransactionEntity> createdAtAfterOrEqualTo(Instant from) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<TransactionEntity> createdAtBeforeOrEqualTo(Instant to) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), to);
    }

    public static Specification<TransactionEntity> hasRiskLevel(RiskLevel riskLevel) {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("riskLevel"), riskLevel));
    }

}
