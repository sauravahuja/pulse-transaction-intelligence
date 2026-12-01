package com.pulse.api.investigation.service;

import com.pulse.api.investigation.domain.InvestigationAction;
import com.pulse.api.investigation.domain.InvestigationStatus;
import com.pulse.api.investigation.dto.*;
import com.pulse.api.investigation.entity.InvestigationHistoryEntity;
import com.pulse.api.investigation.entity.TransactionInvestigationEntity;
import com.pulse.api.investigation.repository.InvestigationHistoryRepository;
import com.pulse.api.investigation.repository.InvestigationRepository;
import com.pulse.api.investigation.specification.InvestigationSpecification;
import com.pulse.api.transaction.domain.TransactionStatus;
import com.pulse.api.transaction.entity.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class InvestigationService {

    private final InvestigationRepository investigationRepository;
    private final InvestigationHistoryRepository investigationHistoryRepository;

    public InvestigationService(InvestigationRepository investigationRepository, InvestigationHistoryRepository investigationHistoryRepository) {
        this.investigationRepository = investigationRepository;
        this.investigationHistoryRepository = investigationHistoryRepository;
    }

    @Transactional
    public void openInvestigationIfAbsent(TransactionEntity transactionEntity, String performedBy) {

        if (transactionEntity.getStatus() != TransactionStatus.FLAGGED) {
            return;
        }
        if (investigationRepository.existsByTransaction_Id(transactionEntity.getId())) {
            return;
        }
        TransactionInvestigationEntity transactionInvestigationEntity = new TransactionInvestigationEntity(transactionEntity);
        TransactionInvestigationEntity savedInvestigation = investigationRepository.save(transactionInvestigationEntity);

        InvestigationHistoryEntity investigationHistoryEntity = new InvestigationHistoryEntity(
                savedInvestigation, InvestigationAction.CREATED,
                null,
                InvestigationStatus.OPEN,
                "Investigation automatically created because the transaction was flagged.",
                performedBy
        );
        investigationHistoryRepository.save(investigationHistoryEntity);
    }

    @Transactional(readOnly = true)
    public Page<InvestigationResponse> getInvestigations(
            InvestigationStatus status,
            String assignedTo,
            Pageable pageable) {

        Specification<TransactionInvestigationEntity> specification =
                Specification.unrestricted();

        if (status != null) {
            specification = specification.and(
                    InvestigationSpecification.hasStatus(status)
            );
        }

        if (assignedTo != null && !assignedTo.isBlank()) {
            specification = specification.and(
                    InvestigationSpecification.assignedTo(assignedTo)
            );
        }

        return investigationRepository.findAll(specification, pageable).map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public InvestigationResponse getInvestigationById(UUID id) {

        TransactionInvestigationEntity investigation = investigationRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Investigation not found with id: " + id));

        return mapToResponse(investigation);
    }

    @Transactional
    public InvestigationResponse updateInvestigationStatus(UUID investigationId, UpdateInvestigationStatusRequest request) {
        TransactionInvestigationEntity investigation = investigationRepository
                .findById(investigationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Investigation not found: " + investigationId));
        InvestigationStatus previousStatus = investigation.getInvestigationStatus();
        InvestigationStatus newStatus = request.newStatus();

        if (!isValidTransition(previousStatus, newStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid investigation status transaction: " + previousStatus + " -> " + newStatus);
        }
        investigation.changeStatus(newStatus);
        InvestigationHistoryEntity history = new InvestigationHistoryEntity(
                investigation,
                InvestigationAction.STATUS_CHANGED,
                previousStatus,
                newStatus,
                "Investigation status changed from " + previousStatus + " to " + newStatus,
                request.performedBy().trim()
        );
        investigationHistoryRepository.save(history);
        return mapToResponse(investigation);
    }

    @Transactional
    public InvestigationResponse assignInvestigator(UUID investigationId, InvestigationAssignmentRequest request){
        TransactionInvestigationEntity investigation = investigationRepository.findById(investigationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Investigation not found: " + investigationId));
        String previousAssignee = investigation.getAssignedTo();
        String newAssignee = request.assignedTo().trim();

        if(previousAssignee != null && previousAssignee.equalsIgnoreCase(newAssignee)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Investigation is already assigned to " + newAssignee);
        }

        investigation.assignTo(newAssignee);

        String note;
        if(previousAssignee == null){
            note = "Investigation is assigned to " + newAssignee;
        } else {
            note = "Investigation is reassigned from " + previousAssignee + " to " + newAssignee;
        }

        InvestigationHistoryEntity history = new InvestigationHistoryEntity(
                investigation,
                InvestigationAction.ASSIGNED,
                null,
                null,
                note,
                request.performedBy().trim()
        );
        investigationHistoryRepository.save(history);

        return mapToResponse(investigation);
    }

    @Transactional
    public InvestigationResponse addInvestigationNote(UUID investigationId, AddInvestigationNoteRequest request){
        TransactionInvestigationEntity investigation = investigationRepository.findById(investigationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Investigation not found: " + investigationId));

        InvestigationHistoryEntity history = new InvestigationHistoryEntity(
                investigation,
                InvestigationAction.NOTE_ADDED,
                null,
                null,
                request.note().trim(),
                request.performedBy().trim()
        );

        investigationHistoryRepository.save(history);
        return mapToResponse(investigation);
    }

    @Transactional(readOnly = true)
    public List<InvestigationHistoryResponse> getInvestigationHistory(UUID investigationId) {
        if (!investigationRepository.existsById(investigationId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Investigation not found: " + investigationId         );
        }

        return investigationHistoryRepository
                .findAllByInvestigation_IdOrderByCreatedAtDesc(investigationId)
                .stream()
                .map(history -> new InvestigationHistoryResponse(
                        history.getId(),
                        history.getAction(),
                        history.getPreviousStatus(),
                        history.getNewStatus(),
                        history.getNote(),
                        history.getPerformedBy(),
                        history.getCreatedAt()
                ))
                .toList();
    }

    private boolean isValidTransition(InvestigationStatus current, InvestigationStatus next) {
        return switch (current) {
            case InvestigationStatus.OPEN -> next == InvestigationStatus.UNDER_REVIEW;
            case InvestigationStatus.UNDER_REVIEW ->
                    next == InvestigationStatus.CONFIRMED_FRAUD || next == InvestigationStatus.FALSE_POSITIVE;
            case InvestigationStatus.CONFIRMED_FRAUD, InvestigationStatus.FALSE_POSITIVE ->
                    next == InvestigationStatus.CLOSED;
            case InvestigationStatus.CLOSED -> false;
        };
    }

    private InvestigationResponse mapToResponse(TransactionInvestigationEntity investigation) {

        var transaction = investigation.getTransaction();

        return new InvestigationResponse(
                investigation.getId(),
                transaction.getId(),
                transaction.getTransactionReference(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getRiskLevel(),
                investigation.getInvestigationStatus(),
                investigation.getAssignedTo(),
                investigation.getCreatedAt(),
                investigation.getUpdatedAt()
        );
    }
}
