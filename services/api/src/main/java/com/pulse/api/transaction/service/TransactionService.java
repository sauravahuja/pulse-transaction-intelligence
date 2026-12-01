package com.pulse.api.transaction.service;

import com.pulse.api.common.exception.DuplicateTransactionException;
import com.pulse.api.common.exception.TransactionNotFoundException;
import com.pulse.api.investigation.service.InvestigationService;
import com.pulse.api.risk.domain.RiskEvaluationResult;
import com.pulse.api.risk.dto.RiskAssessmentResponse;
import com.pulse.api.risk.dto.RiskRuleHitResponse;
import com.pulse.api.risk.engine.RiskEngine;
import com.pulse.api.risk.entity.RiskEvaluationEntity;
import com.pulse.api.risk.entity.RiskRuleHitEntity;
import com.pulse.api.risk.repository.RiskEvaluationRepository;
import com.pulse.api.risk.repository.RiskRuleHitRepository;
import com.pulse.api.transaction.domain.RiskLevel;
import com.pulse.api.transaction.domain.TransactionStatus;
import com.pulse.api.transaction.domain.TransactionType;
import com.pulse.api.transaction.dto.PageResponse;
import com.pulse.api.transaction.dto.TransactionResponse;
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
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final RiskEngine riskEngine;
    private final RiskEvaluationRepository riskEvaluationRepository;
    private final RiskRuleHitRepository riskRuleHitRepository;
    private final InvestigationService investigationService;

    public TransactionService(
            TransactionRepository transactionRepository,
            RiskEngine riskEngine,
            RiskEvaluationRepository riskEvaluationRepository,
            RiskRuleHitRepository riskRuleHitRepository,
            InvestigationService investigationService
    ) {
        this.transactionRepository = transactionRepository;
        this.riskEngine = riskEngine;
        this.riskEvaluationRepository = riskEvaluationRepository;
        this.riskRuleHitRepository = riskRuleHitRepository;
        this.investigationService = investigationService;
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

        // Evaluate
        RiskEvaluationResult evaluation = riskEngine.evaluate(transaction);

        // Update transaction's latest risk level and status
        transaction.applyRiskAssessment(evaluation.riskLevel());

        // Save the transaction
        TransactionEntity savedTransaction = transactionRepository.save(transaction);

        // Create Risk Evaluation record
        RiskEvaluationEntity riskEvaluation = new RiskEvaluationEntity(savedTransaction, evaluation.riskScore(), evaluation.riskLevel(), "risk-engine-v1");

        // Save the Evaluation
        RiskEvaluationEntity saveEvaluation = riskEvaluationRepository.save(riskEvaluation);

        // Converting rules triggered to database entity
        List<RiskRuleHitEntity> ruleHits = evaluation.triggeredRules()
                .stream()
                .map(rule -> new RiskRuleHitEntity(saveEvaluation, rule.ruleCode(), rule.ruleName(), rule.scoreContribution(), rule.explanation()))
                .toList();

        // Save all triggered rule records
        if(!ruleHits.isEmpty()){
            riskRuleHitRepository.saveAll(ruleHits);
        }

        investigationService.openInvestigationIfAbsent(savedTransaction, "SYSTEM");

        return savedTransaction;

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

    @Transactional(readOnly = true)
    public RiskAssessmentResponse getLatestRiskAssessment(UUID transactionId) {

        RiskEvaluationEntity evaluation = riskEvaluationRepository
                .findFirstByTransaction_IdOrderByEvaluatedAtDesc(transactionId)
                .orElseThrow(() -> new IllegalStateException(
                        "Risk evaluation not found for transaction: " + transactionId
                ));

        List<RiskRuleHitResponse> triggeredRules = riskRuleHitRepository
                .findAllByRiskEvaluation_Id(evaluation.getId())
                .stream()
                .map(rule -> new RiskRuleHitResponse(
                        rule.getRuleCode(),
                        rule.getRuleName(),
                        rule.getScoreContribution(),
                        rule.getExplanation()
                ))
                .toList();

        return new RiskAssessmentResponse(
                evaluation.getId(),
                evaluation.getRiskScore(),
                evaluation.getRiskLevel(),
                evaluation.getEngineVersion(),
                evaluation.getEvaluatedAt(),
                triggeredRules
        );
    }

    @Transactional(readOnly = true)
    public List<RiskAssessmentResponse> getRiskEvaluationHistory(UUID transactionId) {

        // Verify that the transaction exists
        getTransactionById(transactionId);

        return riskEvaluationRepository
                .findAllByTransaction_IdOrderByEvaluatedAtDesc(transactionId)
                .stream()
                .map(evaluation -> {
                    List<RiskRuleHitResponse> triggeredRules =
                            riskRuleHitRepository
                                    .findAllByRiskEvaluation_Id(evaluation.getId())
                                    .stream()
                                    .map(rule -> new RiskRuleHitResponse(
                                            rule.getRuleCode(),
                                            rule.getRuleName(),
                                            rule.getScoreContribution(),
                                            rule.getExplanation()
                                    ))
                                    .toList();

                    return new RiskAssessmentResponse(
                            evaluation.getId(),
                            evaluation.getRiskScore(),
                            evaluation.getRiskLevel(),
                            evaluation.getEngineVersion(),
                            evaluation.getEvaluatedAt(),
                            triggeredRules
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TransactionEntity> getFlaggedTransactions(RiskLevel riskLevel, Pageable pageable){
        Specification<TransactionEntity> specification = Specification.unrestricted();
        specification = Specification.where(TransactionSpecification.hasStatus(TransactionStatus.FLAGGED));
        if(riskLevel != null){
            specification = specification.and(TransactionSpecification.hasRiskLevel(riskLevel));
        }
        return transactionRepository.findAll(specification, pageable);
    }
}
