package com.epm.ram.repository;

import com.epm.ram.entity.AlertStatus;
import com.epm.ram.entity.RiskAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RiskAlertRepository extends JpaRepository<RiskAlert, UUID> {

    Optional<RiskAlert> findByAlertCode(String alertCode);

    boolean existsByAlertCode(String alertCode);

    List<RiskAlert> findByRamMatrixIdAndStatus(UUID ramMatrixId, AlertStatus status);

    List<RiskAlert> findByCompetencyRiskId(UUID competencyRiskId);

    @Query("SELECT ra FROM RiskAlert ra WHERE ra.status IN ('ACTIVE', 'ACKNOWLEDGED', 'IN_PROGRESS') " +
           "ORDER BY ra.priority, ra.triggeredAt DESC")
    List<RiskAlert> findActiveAlerts();

    @Query("SELECT ra FROM RiskAlert ra WHERE ra.status IN ('ACTIVE', 'ACKNOWLEDGED', 'IN_PROGRESS') " +
           "AND ra.ramMatrix.id = :matrixId ORDER BY ra.priority, ra.triggeredAt DESC")
    List<RiskAlert> findActiveAlertsByMatrix(@Param("matrixId") UUID matrixId);

    @Query("SELECT ra FROM RiskAlert ra WHERE ra.priority = 'URGENT' AND ra.status = 'ACTIVE'")
    List<RiskAlert> findUrgentAlerts();

    @Query("SELECT ra FROM RiskAlert ra WHERE ra.dueDate < :date AND ra.status NOT IN ('RESOLVED', 'CLOSED')")
    List<RiskAlert> findOverdueAlerts(@Param("date") LocalDate date);

    @Query("SELECT ra FROM RiskAlert ra WHERE ra.assignedTo = :userId AND ra.status NOT IN ('RESOLVED', 'CLOSED')")
    List<RiskAlert> findAlertsByAssignee(@Param("userId") UUID userId);

    @Query("SELECT ra FROM RiskAlert ra WHERE ra.escalationLevel > 0 AND ra.status NOT IN ('RESOLVED', 'CLOSED')")
    List<RiskAlert> findEscalatedAlerts();

    @Query("SELECT COUNT(ra) FROM RiskAlert ra WHERE ra.ramMatrix.id = :matrixId AND ra.status = :status")
    Long countByMatrixAndStatus(@Param("matrixId") UUID matrixId, @Param("status") AlertStatus status);

    @Query("SELECT ra FROM RiskAlert ra WHERE ra.triggeredAt >= :since AND ra.ramMatrix.id = :matrixId")
    List<RiskAlert> findRecentAlerts(@Param("matrixId") UUID matrixId, @Param("since") LocalDateTime since);
}
