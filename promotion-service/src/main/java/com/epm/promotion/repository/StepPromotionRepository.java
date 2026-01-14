package com.epm.promotion.repository;

import com.epm.promotion.entity.StepPromotion;
import com.epm.promotion.enums.PromotionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StepPromotionRepository extends JpaRepository<StepPromotion, UUID> {

    Optional<StepPromotion> findByPromotionCode(String promotionCode);

    Page<StepPromotion> findByEmployeeId(UUID employeeId, Pageable pageable);

    List<StepPromotion> findByEmployeeIdOrderByProposedAtDesc(UUID employeeId);

    Page<StepPromotion> findByStatus(PromotionStatus status, Pageable pageable);

    Page<StepPromotion> findByProposedBy(UUID proposedBy, Pageable pageable);

    @Query("SELECT p FROM StepPromotion p WHERE p.employeeId = :employeeId " +
           "AND p.status NOT IN ('COMPLETED', 'CANCELLED')")
    Optional<StepPromotion> findActivePromotionForEmployee(@Param("employeeId") UUID employeeId);

    @Query("SELECT p FROM StepPromotion p WHERE p.departmentId = :departmentId")
    Page<StepPromotion> findByDepartment(@Param("departmentId") UUID departmentId, Pageable pageable);

    @Query("SELECT p FROM StepPromotion p WHERE p.ladderId = :ladderId")
    Page<StepPromotion> findByLadder(@Param("ladderId") UUID ladderId, Pageable pageable);

    @Query("SELECT COUNT(p) FROM StepPromotion p WHERE p.status = :status")
    long countByStatus(@Param("status") PromotionStatus status);

    @Query("SELECT p.status, COUNT(p) FROM StepPromotion p GROUP BY p.status")
    List<Object[]> countByStatusGrouped();

    @Query("SELECT p.ladderId, p.ladderName, COUNT(p) FROM StepPromotion p GROUP BY p.ladderId, p.ladderName")
    List<Object[]> countByLadderGrouped();

    @Query("SELECT p.departmentId, COUNT(p) FROM StepPromotion p GROUP BY p.departmentId")
    List<Object[]> countByDepartmentGrouped();

    @Query("SELECT p FROM StepPromotion p WHERE p.status = 'IN_PROGRESS' " +
           "AND p.targetCompletionDate < :now")
    List<StepPromotion> findOverduePromotions(@Param("now") LocalDateTime now);

    @Query(value = "SELECT AVG(EXTRACT(EPOCH FROM (p.completed_at - p.proposed_at))/86400) " +
           "FROM step_promotion p WHERE p.status = 'COMPLETED' AND p.completed_at IS NOT NULL", nativeQuery = true)
    Double getAverageCompletionDays();

    @Query("SELECT p FROM StepPromotion p WHERE p.status IN ('VALIDATED', 'IN_PROGRESS') " +
           "ORDER BY p.proposedAt DESC")
    Page<StepPromotion> findActivePromotions(Pageable pageable);
}
