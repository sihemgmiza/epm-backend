package com.epm.ram.repository;

import com.epm.ram.entity.RiskHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RiskHistoryRepository extends JpaRepository<RiskHistory, UUID> {

    List<RiskHistory> findByCompetencyRiskIdOrderBySnapshotDateDesc(UUID competencyRiskId);

    @Query("SELECT rh FROM RiskHistory rh WHERE rh.competencyRisk.id = :riskId " +
           "AND rh.snapshotDate BETWEEN :startDate AND :endDate ORDER BY rh.snapshotDate")
    List<RiskHistory> findHistoryInDateRange(@Param("riskId") UUID riskId,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);

    @Query("SELECT rh FROM RiskHistory rh WHERE rh.competencyRisk.id = :riskId " +
           "ORDER BY rh.snapshotDate DESC LIMIT 1")
    Optional<RiskHistory> findLatestHistory(@Param("riskId") UUID riskId);

    @Query("SELECT rh FROM RiskHistory rh WHERE rh.competencyRisk.ramMatrix.id = :matrixId " +
           "AND rh.snapshotDate = :date")
    List<RiskHistory> findMatrixHistoryAtDate(@Param("matrixId") UUID matrixId, @Param("date") LocalDate date);

    @Query("SELECT DISTINCT rh.snapshotDate FROM RiskHistory rh WHERE rh.competencyRisk.ramMatrix.id = :matrixId " +
           "ORDER BY rh.snapshotDate DESC")
    List<LocalDate> findSnapshotDatesForMatrix(@Param("matrixId") UUID matrixId, Pageable pageable);
}
