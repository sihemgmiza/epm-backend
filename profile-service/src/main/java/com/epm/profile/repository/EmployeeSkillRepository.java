package com.epm.profile.repository;

import com.epm.profile.entity.EmployeeSkill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;

@Repository
public interface EmployeeSkillRepository extends JpaRepository<EmployeeSkill, UUID> {

    List<EmployeeSkill> findByEmployeeId(UUID employeeId);

    List<EmployeeSkill> findByCompetencyId(UUID competencyId);

    Optional<EmployeeSkill> findByEmployeeIdAndCompetencyId(UUID employeeId, UUID competencyId);

    boolean existsByEmployeeIdAndCompetencyId(UUID employeeId, UUID competencyId);

    @Query("SELECT es FROM EmployeeSkill es WHERE es.employeeId = :employeeId AND es.isKeySkill = true")
    List<EmployeeSkill> findKeySkillsByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT es FROM EmployeeSkill es WHERE es.employeeId = :employeeId AND es.validatedLevel IS NOT NULL")
    List<EmployeeSkill> findValidatedByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT es FROM EmployeeSkill es WHERE es.employeeId = :employeeId AND es.validatedLevel IS NULL")
    List<EmployeeSkill> findPendingValidationByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("""
        SELECT es FROM EmployeeSkill es
        WHERE es.employeeId = :employeeId
        AND es.validatedLevel IS NOT NULL
        AND (es.declaredLevel - es.validatedLevel) >= :minGap
        """)
    List<EmployeeSkill> findWithGapByEmployeeId(@Param("employeeId") UUID employeeId, @Param("minGap") int minGap);

    @Query("SELECT COUNT(es) FROM EmployeeSkill es WHERE es.employeeId = :employeeId")
    int countByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT COUNT(es) FROM EmployeeSkill es WHERE es.employeeId = :employeeId AND es.validatedLevel IS NOT NULL")
    int countValidatedByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT AVG(es.declaredLevel) FROM EmployeeSkill es WHERE es.employeeId = :employeeId")
    BigDecimal avgDeclaredLevelByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT AVG(es.validatedLevel) FROM EmployeeSkill es WHERE es.employeeId = :employeeId AND es.validatedLevel IS NOT NULL")
    BigDecimal avgValidatedLevelByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("""
        SELECT es FROM EmployeeSkill es
        WHERE (:employeeId IS NULL OR es.employeeId = :employeeId)
        AND (:competencyId IS NULL OR es.competencyId = :competencyId)
        AND (:minLevel IS NULL OR es.declaredLevel >= :minLevel)
        AND (:maxLevel IS NULL OR es.declaredLevel <= :maxLevel)
        AND (:isValidated IS NULL OR (:isValidated = true AND es.validatedLevel IS NOT NULL) OR (:isValidated = false AND es.validatedLevel IS NULL))
        AND (:isKeySkill IS NULL OR es.isKeySkill = :isKeySkill)
        """)
    Page<EmployeeSkill> search(
        @Param("employeeId") UUID employeeId,
        @Param("competencyId") UUID competencyId,
        @Param("minLevel") Integer minLevel,
        @Param("maxLevel") Integer maxLevel,
        @Param("isValidated") Boolean isValidated,
        @Param("isKeySkill") Boolean isKeySkill,
        Pageable pageable);

    @Query("SELECT es.employeeId, COUNT(es) FROM EmployeeSkill es GROUP BY es.employeeId")
    List<Object[]> countSkillsPerEmployee();

    @Query("""
        SELECT es FROM EmployeeSkill es
        WHERE es.employeeId = :employeeId
        ORDER BY COALESCE(es.validatedLevel, es.declaredLevel) DESC
        """)
    List<EmployeeSkill> findTopSkillsByEmployeeId(@Param("employeeId") UUID employeeId, Pageable pageable);
}
