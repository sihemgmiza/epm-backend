package com.epm.objective.repository;

import com.epm.objective.entity.Objective;
import com.epm.objective.entity.ObjectiveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ObjectiveRepository extends JpaRepository<Objective, UUID> {

    List<Objective> findByEmployeeIdAndCycleIdOrderByWeightDesc(UUID employeeId, UUID cycleId);

    List<Objective> findByEmployeeIdAndCycleId(UUID employeeId, UUID cycleId);

    List<Objective> findByManagerIdAndCycleId(UUID managerId, UUID cycleId);

    int countByEmployeeIdAndCycleId(UUID employeeId, UUID cycleId);

    @Query("SELECT o FROM Objective o LEFT JOIN FETCH o.keyResults WHERE o.id = :id")
    java.util.Optional<Objective> findByIdWithDetails(@Param("id") UUID id);

    List<Objective> findByCycleIdOrderByCreatedAtDesc(UUID cycleId);

    Page<Objective> findByCycleId(UUID cycleId, Pageable pageable);

    List<Objective> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);

    List<Objective> findByParentObjectiveId(UUID parentId);

    @Query("SELECT o FROM Objective o WHERE o.cycle.id = :cycleId AND o.status = :status")
    List<Objective> findByCycleAndStatus(@Param("cycleId") UUID cycleId, @Param("status") ObjectiveStatus status);

    @Query("SELECT o FROM Objective o WHERE o.managerId = :managerId AND o.status = 'PENDING_VALIDATION'")
    List<Objective> findPendingValidationByManager(@Param("managerId") UUID managerId);

    @Query("SELECT o FROM Objective o WHERE o.cycle.id = :cycleId AND o.parentObjective IS NULL")
    List<Objective> findRootObjectivesByCycle(@Param("cycleId") UUID cycleId);

    @Query("SELECT o FROM Objective o WHERE o.employeeId = :empId AND o.cycle.id = :cycleId AND o.type = 'CASCADED'")
    List<Objective> findCascadedObjectives(@Param("empId") UUID employeeId, @Param("cycleId") UUID cycleId);

    @Query("SELECT COUNT(o) FROM Objective o WHERE o.cycle.id = :cycleId AND o.employeeId = :empId")
    int countByEmployeeAndCycle(@Param("empId") UUID employeeId, @Param("cycleId") UUID cycleId);

    @Query("SELECT SUM(o.weight) FROM Objective o WHERE o.cycle.id = :cycleId AND o.employeeId = :empId")
    Integer sumWeightByEmployeeAndCycle(@Param("empId") UUID employeeId, @Param("cycleId") UUID cycleId);

    @Query("SELECT AVG(o.progressPercentage) FROM Objective o WHERE o.cycle.id = :cycleId")
    Double getAverageProgressByCycle(@Param("cycleId") UUID cycleId);

    @Query("SELECT AVG(o.smartScore) FROM Objective o WHERE o.cycle.id = :cycleId")
    Double getAverageSmartScoreByCycle(@Param("cycleId") UUID cycleId);

    @Query("SELECT o.status, COUNT(o) FROM Objective o WHERE o.cycle.id = :cycleId GROUP BY o.status")
    List<Object[]> countByStatusAndCycle(@Param("cycleId") UUID cycleId);

    @Query("SELECT o.category, COUNT(o) FROM Objective o WHERE o.cycle.id = :cycleId GROUP BY o.category")
    List<Object[]> countByCategoryAndCycle(@Param("cycleId") UUID cycleId);

    @Query("SELECT DISTINCT o.employeeId FROM Objective o WHERE o.cycle.id = :cycleId")
    List<UUID> findEmployeesWithObjectives(@Param("cycleId") UUID cycleId);

    @Query("SELECT o FROM Objective o WHERE o.cycle.id = :cycleId AND o.status IN ('AT_RISK', 'BEHIND')")
    List<Objective> findAtRiskObjectives(@Param("cycleId") UUID cycleId);

    @Query("SELECT o FROM Objective o WHERE o.dueDate BETWEEN :start AND :end AND o.status NOT IN ('COMPLETED', 'CANCELLED')")
    List<Objective> findUpcomingDeadlines(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
