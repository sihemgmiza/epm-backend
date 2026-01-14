package com.epm.review.repository;

import com.epm.review.entity.SuccessionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public interface SuccessionPlanRepository extends JpaRepository<SuccessionPlan, UUID> {

    Optional<SuccessionPlan> findByPositionId(UUID positionId);

    List<SuccessionPlan> findByDepartmentId(UUID departmentId);

    List<SuccessionPlan> findByStatus(SuccessionPlan.PlanStatus status);

    List<SuccessionPlan> findByRiskLevel(SuccessionPlan.RiskLevel riskLevel);

    @Query("SELECT p FROM SuccessionPlan p WHERE p.criticality = :criticality AND p.status = 'ACTIVE'")
    List<SuccessionPlan> findByCriticality(@Param("criticality") SuccessionPlan.PositionCriticality criticality);

    @Query("SELECT p FROM SuccessionPlan p WHERE p.riskLevel IN :riskLevels AND p.status = 'ACTIVE'")
    List<SuccessionPlan> findHighRiskPlans(@Param("riskLevels") List<SuccessionPlan.RiskLevel> riskLevels);

    @Query("SELECT p FROM SuccessionPlan p WHERE p.incumbentId = :incumbentId")
    List<SuccessionPlan> findByIncumbentId(@Param("incumbentId") UUID incumbentId);

    @Query("SELECT p FROM SuccessionPlan p WHERE p.status = 'ACTIVE' " +
           "AND NOT EXISTS (SELECT c FROM SuccessionCandidate c WHERE c.plan = p AND c.status = 'ACTIVE')")
    List<SuccessionPlan> findPlansWithoutCandidates();

    @Query("SELECT p FROM SuccessionPlan p WHERE p.status = 'ACTIVE' " +
           "AND p.expectedVacancyDate IS NOT NULL AND p.expectedVacancyDate <= :date")
    List<SuccessionPlan> findUpcomingVacancies(@Param("date") LocalDate date);

    @Query("SELECT p.criticality, COUNT(p) FROM SuccessionPlan p WHERE p.status = 'ACTIVE' GROUP BY p.criticality")
    List<Object[]> countByCriticality();

    @Query("SELECT p.riskLevel, COUNT(p) FROM SuccessionPlan p WHERE p.status = 'ACTIVE' GROUP BY p.riskLevel")
    List<Object[]> countByRiskLevel();

    @Query("SELECT COUNT(p) FROM SuccessionPlan p WHERE p.status = 'ACTIVE' " +
           "AND EXISTS (SELECT c FROM SuccessionCandidate c WHERE c.plan = p AND c.readiness = 'READY_NOW' AND c.status = 'ACTIVE')")
    long countPlansWithReadyNowCandidate();
}
