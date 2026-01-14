package com.epm.objective.repository;

import com.epm.objective.entity.CyclePeriod;
import com.epm.objective.entity.CycleStatus;
import com.epm.objective.entity.ObjectiveCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ObjectiveCycleRepository extends JpaRepository<ObjectiveCycle, UUID> {

    Page<ObjectiveCycle> findByOrganizationId(UUID organizationId, Pageable pageable);

    List<ObjectiveCycle> findByYearOrderByStartDateDesc(Integer year);

    List<ObjectiveCycle> findByStatusOrderByStartDateDesc(CycleStatus status);

    Optional<ObjectiveCycle> findByOrganizationIdAndYearAndPeriod(UUID orgId, Integer year, CyclePeriod period);

    @Query("SELECT c FROM ObjectiveCycle c WHERE c.status IN :statuses ORDER BY c.startDate DESC")
    List<ObjectiveCycle> findActiveOrUpcoming(@Param("statuses") List<CycleStatus> statuses);

    @Query("SELECT c FROM ObjectiveCycle c WHERE c.departmentId = :deptId OR c.departmentId IS NULL ORDER BY c.startDate DESC")
    List<ObjectiveCycle> findByDepartmentOrGlobal(@Param("deptId") UUID departmentId);

    @Query("SELECT c FROM ObjectiveCycle c WHERE :today BETWEEN c.definitionStartDate AND c.definitionEndDate")
    List<ObjectiveCycle> findCyclesInDefinitionPhase(@Param("today") LocalDate today);

    @Query("SELECT c FROM ObjectiveCycle c WHERE :today BETWEEN c.startDate AND c.endDate AND c.status = 'IN_PROGRESS'")
    List<ObjectiveCycle> findActiveCycles(@Param("today") LocalDate today);

    @Query("SELECT c FROM ObjectiveCycle c WHERE (c.organizationId = :orgId OR c.organizationId IS NULL) AND :today BETWEEN c.startDate AND c.endDate AND c.status = 'IN_PROGRESS'")
    List<ObjectiveCycle> findActiveCycles(@Param("orgId") UUID organizationId, @Param("today") LocalDate today);
}
