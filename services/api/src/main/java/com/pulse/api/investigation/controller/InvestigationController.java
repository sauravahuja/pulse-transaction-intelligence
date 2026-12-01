package com.pulse.api.investigation.controller;

import com.pulse.api.investigation.domain.InvestigationStatus;
import com.pulse.api.investigation.dto.*;
import com.pulse.api.investigation.service.InvestigationService;
import com.pulse.api.transaction.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/investigations")
public class InvestigationController {

    private final InvestigationService investigationService;

    public InvestigationController(InvestigationService investigationService) {
        this.investigationService = investigationService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<InvestigationResponse>> getInvestigations(
            @RequestParam(required = false) InvestigationStatus status,
            @RequestParam(required = false) String assignedTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (size < 1) {
            throw new IllegalArgumentException("Page size must be at least 1");
        }

        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<InvestigationResponse> result = investigationService.getInvestigations(status, assignedTo, pageable);

        return ResponseEntity.ok(new PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvestigationResponse> getInvestigationById(@PathVariable UUID id) {
        return ResponseEntity.ok(investigationService.getInvestigationById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<InvestigationResponse> updateInvestigationStatus(@PathVariable UUID id, @Valid @RequestBody UpdateInvestigationStatusRequest request) {
        return ResponseEntity.ok(investigationService.updateInvestigationStatus(id, request));
    }

    @PatchMapping("/{id}/assignment")
    public ResponseEntity<InvestigationResponse> assignInvestigator(@PathVariable UUID id, @Valid @RequestBody InvestigationAssignmentRequest request) {
        return ResponseEntity.ok(investigationService.assignInvestigator(id, request));
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<InvestigationResponse> addInvestigationNote(@PathVariable UUID id, @Valid @RequestBody AddInvestigationNoteRequest request) {
        return ResponseEntity.ok(investigationService.addInvestigationNote(id, request));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<InvestigationHistoryResponse>> getInvestigationHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(investigationService.getInvestigationHistory(id));
    }

}