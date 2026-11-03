package com.pulse.api.transaction.service;

import com.pulse.api.common.exception.DuplicateTransactionException;
import com.pulse.api.common.exception.TransactionNotFoundException;
import com.pulse.api.transaction.domain.TransactionStatus;
import com.pulse.api.transaction.domain.TransactionType;
import com.pulse.api.transaction.entity.TransactionEntity;
import com.pulse.api.transaction.repository.TransactionRepository;
import com.pulse.api.transaction.specification.TransactionSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionEntity createTransaction(String transactionReference, UUID accountId, BigDecimal amount, String currency, TransactionType transactionType) {

        if (transactionReference == null || transactionReference.isBlank()) {
            throw new IllegalArgumentException("Transaction Reference is required!");
        }

        transactionReference = transactionReference.trim();

        if (transactionRepository.existsByTransactionReference(transactionReference)) {
            throw new DuplicateTransactionException("Transaction reference already exists");
        }

        if (accountId == null) {
            throw new IllegalArgumentException("Account ID is required");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero");
        }

        if (currency == null || !currency.trim().matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("Transaction currency must be a valid 3 letter code");
        }

        currency = currency.trim().toUpperCase(Locale.ROOT);

        if (transactionType == null) {
            throw new IllegalArgumentException("Transaction type is required");
        }

        TransactionEntity transaction = new TransactionEntity(transactionReference, accountId, amount, currency, transactionType);

        return transactionRepository.save(transaction);
    }

    @Transactional(readOnly = true)
    public TransactionEntity getTransactionById(UUID id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public TransactionEntity getTransactionByReference(String transactionReference) {
        if (transactionReference == null || transactionReference.isBlank()) {
            throw new IllegalArgumentException("Transaction reference is required");
        }
        return transactionRepository.findByTransactionReference(transactionReference.trim())
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with reference: " + transactionReference.trim()));
    }

    @Transactional(readOnly = true)
    public Page<TransactionEntity> getAllTransactions(UUID accountId, TransactionStatus status, TransactionType type, Instant from, Instant to, Pageable pageable) {
        Specification<TransactionEntity> specification = Specification.unrestricted();
        if (accountId != null) {
            specification = specification.and(TransactionSpecification.hasAccountId(accountId));
        }
        if (status != null) {
            specification = specification.and(TransactionSpecification.hasStatus(status));
        }
        if (type != null) {
            specification = specification.and(TransactionSpecification.hasTransactionType(type));
        }

        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }
        if (from != null) {
            specification = specification.and(TransactionSpecification.createdAtAfterOrEqualTo(from));
        }
        if (to != null) {
            specification = specification.and(TransactionSpecification.createdAtBeforeOrEqualTo(to));
        }
        return transactionRepository.findAll(specification, pageable);
    }
}
