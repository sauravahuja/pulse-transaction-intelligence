package com.pulse.api.investigation.repository;

import com.pulse.api.investigation.entity.InvestigationHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InvestigationHistoryRepository extends JpaRepository<InvestigationHistoryEntity, UUID> {

    List<InvestigationHistoryEntity> findAllByInvestigation_IdOrderByCreatedAtDesc(UUID investigationId);
}