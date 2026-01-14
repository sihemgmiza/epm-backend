package com.epm.career.repository;

import com.epm.career.entity.EmployeeCareerPosition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeCareerPositionRepository extends JpaRepository<EmployeeCareerPosition, UUID> {

    Optional<EmployeeCareerPosition> findByEmployeeId(UUID employeeId);

    List<EmployeeCareerPosition> findByLadderId(UUID ladderId);

    List<EmployeeCareerPosition> findByCurrentStepId(UUID stepId);

    @Query("SELECT ecp FROM EmployeeCareerPosition ecp WHERE ecp.promotionEligible = true")
    List<EmployeeCareerPosition> findPromotionEligible();

    @Query("SELECT ecp FROM EmployeeCareerPosition ecp WHERE ecp.ladder.filiere.id = :filiereId")
    List<EmployeeCareerPosition> findByFiliereId(@Param("filiereId") UUID filiereId);

    @Query("SELECT ecp FROM EmployeeCareerPosition ecp " +
           "WHERE (:filiereId IS NULL OR ecp.ladder.filiere.id = :filiereId) " +
           "AND (:ladderId IS NULL OR ecp.ladder.id = :ladderId) " +
           "AND (:stepId IS NULL OR ecp.currentStep.id = :stepId) " +
           "AND (:promotionEligible IS NULL OR ecp.promotionEligible = :promotionEligible) " +
           "AND (:minScore IS NULL OR ecp.adequacyScore >= :minScore) " +
           "AND (:maxScore IS NULL OR ecp.adequacyScore <= :maxScore)")
    Page<EmployeeCareerPosition> findWithFilters(
        @Param("filiereId") UUID filiereId,
        @Param("ladderId") UUID ladderId,
        @Param("stepId") UUID stepId,
        @Param("promotionEligible") Boolean promotionEligible,
        @Param("minScore") BigDecimal minScore,
        @Param("maxScore") BigDecimal maxScore,
        Pageable pageable
    );

    @Query("SELECT AVG(ecp.adequacyScore) FROM EmployeeCareerPosition ecp WHERE ecp.adequacyScore IS NOT NULL")
    BigDecimal findAverageAdequacyScore();

    @Query("SELECT COUNT(ecp) FROM EmployeeCareerPosition ecp WHERE ecp.promotionEligible = true")
    Long countPromotionEligible();

    @Query("SELECT ecp.ladder.filiere.name, COUNT(ecp) FROM EmployeeCareerPosition ecp GROUP BY ecp.ladder.filiere.name")
    List<Object[]> countByFiliere();

    @Query("SELECT ecp.currentStep.name, COUNT(ecp) FROM EmployeeCareerPosition ecp GROUP BY ecp.currentStep.name")
    List<Object[]> countByStep();
}
