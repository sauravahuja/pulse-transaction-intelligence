package com.pulse.api.transaction.controller;

import com.pulse.api.risk.dto.RiskAssessmentResponse;
import com.pulse.api.transaction.domain.RiskLevel;
import com.pulse.api.transaction.domain.TransactionStatus;
import com.pulse.api.transaction.domain.TransactionType;
import com.pulse.api.transaction.dto.PageResponse;
import com.pulse.api.transaction.dto.TransactionDetailResponse;
import com.pulse.api.transaction.dto.TransactionRequest;
import com.pulse.api.transaction.dto.TransactionResponse;
import com.pulse.api.transaction.entity.TransactionEntity;
import com.pulse.api.transaction.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionDetailResponse> createTransaction(@Valid @RequestBody TransactionRequest request) {
        TransactionEntity savedTransaction = transactionService.createTransaction(request.transactionReference(), request.accountId(), request.amount(), request.currency(), request.transactionType());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDetailResponse(savedTransaction));
    }

    @GetMapping("/flagged")
    public ResponseEntity<PageResponse<TransactionResponse>> getAllFlaggedTransactions(
            @RequestParam(required = false) RiskLevel riskLevel,
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<TransactionEntity> transactionPage = transactionService.getFlaggedTransactions(riskLevel, normalizePageable(pageable));
        List<TransactionResponse> content = transactionPage.getContent()
                .stream()
                .map(this::mapToResponse)
                .toList();

        PageResponse<TransactionResponse> response = new PageResponse<>(
                content,
                transactionPage.getNumber(),
                transactionPage.getSize(),
                transactionPage.getTotalElements(),
                transactionPage.getTotalPages(),
                transactionPage.isFirst(),
                transactionPage.isLast()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionDetailResponse> getTransactionById(@PathVariable UUID id) {
        TransactionEntity transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(mapToDetailResponse(transaction));
    }

    @GetMapping("/reference/{transactionReference}")
    public ResponseEntity<TransactionDetailResponse> getTransactionByReferenceId(@PathVariable String transactionReference) {
        TransactionEntity transaction = transactionService.getTransactionByReference(transactionReference);
        return ResponseEntity.ok(mapToDetailResponse(transaction));
    }

    @GetMapping("/{id}/risk-evaluations")
    public ResponseEntity<List<RiskAssessmentResponse>> getRiskEvaluationHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(transactionService.getRiskEvaluationHistory(id)
        );
    }

    @GetMapping
    public ResponseEntity<PageResponse<TransactionResponse>> getAllTransactions(
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {
        Page<TransactionEntity> transactionPage = transactionService.getAllTransactions(
                accountId,
                status,
                type,
                from,
                to,
                normalizePageable(pageable)
        );
        List<TransactionResponse> content = transactionPage.getContent()
                .stream()
                .map(this::mapToResponse)
                .toList();

        PageResponse<TransactionResponse> response = new PageResponse<>(
                content,
                transactionPage.getNumber(),
                transactionPage.getSize(),
                transactionPage.getTotalElements(),
                transactionPage.getTotalPages(),
                transactionPage.isFirst(),
                transactionPage.isLast()
        );
        return ResponseEntity.ok(response);
    }

    private TransactionResponse mapToResponse(TransactionEntity transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionReference(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getTransactionType(),
                transaction.getStatus(),
                transaction.getRiskLevel(),
                transaction.getCreatedAt()
        );
    }

    private TransactionDetailResponse mapToDetailResponse(TransactionEntity transaction) {
        return new TransactionDetailResponse(
                transaction.getId(),
                transaction.getTransactionReference(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getTransactionType(),
                transaction.getStatus(),
                transaction.getCreatedAt(),
                transactionService.getLatestRiskAssessment(transaction.getId())
        );
    }

    private Pageable normalizePageable(Pageable pageable) {
        int pageSize = Math.min(pageable.getPageSize(), 100);
        return PageRequest.of(
                pageable.getPageNumber(),
                pageSize,
                pageable.getSort()
        );
    }
}
