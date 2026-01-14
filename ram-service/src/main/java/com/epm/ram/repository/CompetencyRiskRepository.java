package com.epm.ram.repository;

import com.epm.ram.entity.CompetencyRisk;
import com.epm.ram.entity.RiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public interface CompetencyRiskRepository extends JpaRepository<CompetencyRisk, UUID> {

    List<CompetencyRisk> findByRamMatrixId(UUID ramMatrixId);

    Page<CompetencyRisk> findByRamMatrixId(UUID ramMatrixId, Pageable pageable);

    Optional<CompetencyRisk> findByRamMatrixIdAndCompetencyId(UUID ramMatrixId, UUID competencyId);

    List<CompetencyRisk> findByCompetencyId(UUID competencyId);

    @Query("SELECT cr FROM CompetencyRisk cr WHERE cr.ramMatrix.id = :matrixId AND cr.riskLevel = :level")
    List<CompetencyRisk> findByMatrixAndRiskLevel(@Param("matrixId") UUID matrixId, @Param("level") RiskLevel level);

    @Query("SELECT cr FROM CompetencyRisk cr WHERE cr.ramMatrix.id = :matrixId ORDER BY cr.overallRiskScore DESC")
    List<CompetencyRisk> findTopRisks(@Param("matrixId") UUID matrixId, Pageable pageable);

    @Query("SELECT cr FROM CompetencyRisk cr WHERE cr.riskLevel = 'CRITICAL' AND cr.ramMatrix.isActive = true")
    List<CompetencyRisk> findAllCriticalRisks();

    @Query("SELECT cr FROM CompetencyRisk cr WHERE cr.isCriticalCompetency = true AND cr.ramMatrix.id = :matrixId")
    List<CompetencyRisk> findCriticalCompetencies(@Param("matrixId") UUID matrixId);

    @Query("SELECT cr FROM CompetencyRisk cr WHERE cr.nextReviewDate <= :date")
    List<CompetencyRisk> findRisksDueForReview(@Param("date") LocalDate date);

    @Query("SELECT COUNT(cr) FROM CompetencyRisk cr WHERE cr.ramMatrix.id = :matrixId AND cr.riskLevel = :level")
    Long countByMatrixAndRiskLevel(@Param("matrixId") UUID matrixId, @Param("level") RiskLevel level);

    @Query("SELECT AVG(cr.overallRiskScore) FROM CompetencyRisk cr WHERE cr.ramMatrix.id = :matrixId")
    BigDecimal calculateAverageRiskScore(@Param("matrixId") UUID matrixId);

    @Query("SELECT cr FROM CompetencyRisk cr WHERE cr.keyPersonsCount > 0 AND cr.ramMatrix.id = :matrixId")
    List<CompetencyRisk> findRisksWithKeyPersons(@Param("matrixId") UUID matrixId);
}
