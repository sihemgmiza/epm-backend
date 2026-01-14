package com.epm.ram.repository;

import com.epm.ram.entity.MitigationPlan;
import com.epm.ram.entity.MitigationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MitigationPlanRepository extends JpaRepository<MitigationPlan, UUID> {

    Optional<MitigationPlan> findByPlanCode(String planCode);

    boolean existsByPlanCode(String planCode);

    List<MitigationPlan> findByCompetencyRiskId(UUID competencyRiskId);

    List<MitigationPlan> findByStatus(MitigationStatus status);

    @Query("SELECT mp FROM MitigationPlan mp WHERE mp.competencyRisk.ramMatrix.id = :matrixId")
    List<MitigationPlan> findByMatrix(@Param("matrixId") UUID matrixId);

    @Query("SELECT mp FROM MitigationPlan mp WHERE mp.status IN ('PLANNED', 'IN_PROGRESS')")
    List<MitigationPlan> findActivePlans();

    @Query("SELECT mp FROM MitigationPlan mp WHERE mp.targetEndDate < :date AND mp.status IN ('PLANNED', 'IN_PROGRESS')")
    List<MitigationPlan> findOverduePlans(@Param("date") LocalDate date);

    @Query("SELECT mp FROM MitigationPlan mp WHERE mp.ownerId = :ownerId AND mp.status IN ('PLANNED', 'IN_PROGRESS')")
    List<MitigationPlan> findByOwner(@Param("ownerId") UUID ownerId);

    @Query("SELECT mp FROM MitigationPlan mp WHERE mp.competencyRisk.riskLevel = 'CRITICAL' " +
           "AND mp.status IN ('PLANNED', 'IN_PROGRESS')")
    List<MitigationPlan> findPlansForCriticalRisks();

    @Query("SELECT COUNT(mp) FROM MitigationPlan mp WHERE mp.competencyRisk.ramMatrix.id = :matrixId AND mp.status = :status")
    Long countByMatrixAndStatus(@Param("matrixId") UUID matrixId, @Param("status") MitigationStatus status);

    @Query("SELECT AVG(mp.progressPercentage) FROM MitigationPlan mp WHERE mp.competencyRisk.ramMatrix.id = :matrixId " +
           "AND mp.status IN ('PLANNED', 'IN_PROGRESS')")
    BigDecimal calculateAverageProgress(@Param("matrixId") UUID matrixId);
}
