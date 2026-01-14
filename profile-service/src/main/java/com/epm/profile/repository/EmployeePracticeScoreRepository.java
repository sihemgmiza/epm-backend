package com.epm.profile.repository;

import com.epm.profile.entity.EmployeePracticeScore;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Repository
public interface EmployeePracticeScoreRepository extends JpaRepository<EmployeePracticeScore, UUID> {

    List<EmployeePracticeScore> findByEmployeeId(UUID employeeId);

    @Query("SELECT p FROM EmployeePracticeScore p WHERE p.employeeId = :employeeId AND p.competencyId = :competencyId ORDER BY p.periodEnd DESC")
    List<EmployeePracticeScore> findByEmployeeIdAndCompetencyId(
        @Param("employeeId") UUID employeeId,
        @Param("competencyId") UUID competencyId);

    @Query("""
        SELECT p FROM EmployeePracticeScore p
        WHERE p.employeeId = :employeeId
        AND p.periodEnd >= :startDate
        AND p.periodStart <= :endDate
        ORDER BY p.practiceScore DESC
        """)
    List<EmployeePracticeScore> findByEmployeeIdAndPeriod(
        @Param("employeeId") UUID employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    @Query("""
        SELECT p FROM EmployeePracticeScore p
        WHERE p.employeeId = :employeeId
        ORDER BY p.periodEnd DESC
        """)
    List<EmployeePracticeScore> findLatestByEmployeeId(@Param("employeeId") UUID employeeId, Pageable pageable);

    @Query("SELECT SUM(p.totalHours) FROM EmployeePracticeScore p WHERE p.employeeId = :employeeId AND p.periodEnd >= :since")
    BigDecimal sumHoursByEmployeeIdSince(@Param("employeeId") UUID employeeId, @Param("since") LocalDate since);

    @Query("SELECT AVG(p.practiceScore) FROM EmployeePracticeScore p WHERE p.employeeId = :employeeId")
    BigDecimal avgPracticeScoreByEmployeeId(@Param("employeeId") UUID employeeId);
}
