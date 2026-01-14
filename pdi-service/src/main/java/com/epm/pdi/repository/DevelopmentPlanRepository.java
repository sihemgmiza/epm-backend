package com.epm.pdi.repository;

import com.epm.pdi.entity.DevelopmentPlan;
import com.epm.pdi.entity.PlanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DevelopmentPlanRepository extends JpaRepository<DevelopmentPlan, UUID> {

    Optional<DevelopmentPlan> findByEmployeeIdAndYear(UUID employeeId, Integer year);

    List<DevelopmentPlan> findByEmployeeIdOrderByYearDesc(UUID employeeId);

    @Query("SELECT p FROM DevelopmentPlan p WHERE p.managerId = :managerId AND p.year = :year")
    List<DevelopmentPlan> findByManagerIdAndYear(@Param("managerId") UUID managerId, @Param("year") Integer year);

    @Query("SELECT p FROM DevelopmentPlan p WHERE p.status = :status AND p.year = :year")
    List<DevelopmentPlan> findByStatusAndYear(@Param("status") PlanStatus status, @Param("year") Integer year);

    @Query("SELECT p FROM DevelopmentPlan p WHERE p.status = 'SUBMITTED' AND p.managerId = :managerId")
    List<DevelopmentPlan> findPendingValidationByManager(@Param("managerId") UUID managerId);

    @Query("SELECT COUNT(p) FROM DevelopmentPlan p WHERE p.year = :year AND p.status = :status")
    long countByYearAndStatus(@Param("year") Integer year, @Param("status") PlanStatus status);

    Page<DevelopmentPlan> findByYear(Integer year, Pageable pageable);

    @Query("SELECT p FROM DevelopmentPlan p LEFT JOIN FETCH p.actions WHERE p.id = :id")
    Optional<DevelopmentPlan> findByIdWithActions(@Param("id") UUID id);
}
