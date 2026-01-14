package com.epm.pdi.repository;

import com.epm.pdi.entity.ActionStatus;
import com.epm.pdi.entity.DevelopmentAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface DevelopmentActionRepository extends JpaRepository<DevelopmentAction, UUID> {

    List<DevelopmentAction> findByPlanIdOrderByCreatedAtAsc(UUID planId);

    @Query("SELECT a FROM DevelopmentAction a WHERE a.plan.id = :planId AND a.status = :status")
    List<DevelopmentAction> findByPlanIdAndStatus(@Param("planId") UUID planId, @Param("status") ActionStatus status);

    @Query("SELECT a FROM DevelopmentAction a WHERE a.plan.employeeId = :employeeId AND a.plannedEndDate < :date AND a.status NOT IN ('COMPLETED', 'CANCELLED')")
    List<DevelopmentAction> findOverdueActions(@Param("employeeId") UUID employeeId, @Param("date") LocalDate date);

    @Query("SELECT a FROM DevelopmentAction a WHERE a.plan.employeeId = :employeeId AND a.plannedStartDate BETWEEN :startDate AND :endDate")
    List<DevelopmentAction> findUpcomingActions(@Param("employeeId") UUID employeeId,
                                                  @Param("startDate") LocalDate startDate,
                                                  @Param("endDate") LocalDate endDate);

    @Query("SELECT a FROM DevelopmentAction a WHERE a.requiresValidation = true AND a.validatedBy IS NULL AND a.status = 'COMPLETED' AND a.plan.managerId = :managerId")
    List<DevelopmentAction> findActionsNeedingValidation(@Param("managerId") UUID managerId);

    @Query("SELECT a FROM DevelopmentAction a WHERE a.competencyId = :competencyId AND a.plan.employeeId = :employeeId")
    List<DevelopmentAction> findByCompetencyIdAndEmployeeId(@Param("competencyId") UUID competencyId,
                                                             @Param("employeeId") UUID employeeId);

    @Query("SELECT COUNT(a) FROM DevelopmentAction a WHERE a.plan.id = :planId AND a.status = 'COMPLETED'")
    long countCompletedByPlanId(@Param("planId") UUID planId);
}
