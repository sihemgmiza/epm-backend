package com.epm.ram.repository;

import com.epm.ram.entity.MitigationAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface MitigationActionRepository extends JpaRepository<MitigationAction, UUID> {

    List<MitigationAction> findByMitigationPlanIdOrderByActionOrder(UUID planId);

    @Query("SELECT ma FROM MitigationAction ma WHERE ma.assignedTo = :userId AND ma.status IN ('PLANNED', 'IN_PROGRESS')")
    List<MitigationAction> findByAssignee(@Param("userId") UUID userId);

    @Query("SELECT ma FROM MitigationAction ma WHERE ma.dueDate < :date AND ma.status IN ('PLANNED', 'IN_PROGRESS')")
    List<MitigationAction> findOverdueActions(@Param("date") LocalDate date);

    @Query("SELECT COUNT(ma) FROM MitigationAction ma WHERE ma.mitigationPlan.id = :planId AND ma.status = 'COMPLETED'")
    Long countCompletedByPlan(@Param("planId") UUID planId);

    @Query("SELECT COUNT(ma) FROM MitigationAction ma WHERE ma.mitigationPlan.id = :planId")
    Long countByPlan(@Param("planId") UUID planId);
}
