package com.epm.workflow.repository;

import com.epm.workflow.entity.WorkflowDelegation;
import com.epm.workflow.enums.MatrixType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkflowDelegationRepository extends JpaRepository<WorkflowDelegation, UUID> {

    @Query("SELECT d FROM WorkflowDelegation d WHERE d.delegatorId = :delegatorId " +
           "AND d.active = true AND d.startDate <= :now AND d.endDate >= :now")
    List<WorkflowDelegation> findActiveDelegationsByDelegator(
        @Param("delegatorId") UUID delegatorId,
        @Param("now") LocalDateTime now);

    @Query("SELECT d FROM WorkflowDelegation d WHERE d.delegateId = :delegateId " +
           "AND d.active = true AND d.startDate <= :now AND d.endDate >= :now")
    List<WorkflowDelegation> findActiveDelegationsForDelegate(
        @Param("delegateId") UUID delegateId,
        @Param("now") LocalDateTime now);

    @Query("SELECT d FROM WorkflowDelegation d WHERE d.delegatorId = :delegatorId " +
           "AND d.active = true AND d.startDate <= :now AND d.endDate >= :now " +
           "AND (d.matrixType IS NULL OR d.matrixType = :matrixType)")
    Optional<WorkflowDelegation> findActiveDelegation(
        @Param("delegatorId") UUID delegatorId,
        @Param("matrixType") MatrixType matrixType,
        @Param("now") LocalDateTime now);

    List<WorkflowDelegation> findByDelegatorIdOrderByCreatedAtDesc(UUID delegatorId);

    List<WorkflowDelegation> findByDelegateIdOrderByCreatedAtDesc(UUID delegateId);

    @Query("SELECT d FROM WorkflowDelegation d WHERE d.active = true AND d.endDate < :now")
    List<WorkflowDelegation> findExpiredDelegations(@Param("now") LocalDateTime now);

    @Query("SELECT d FROM WorkflowDelegation d WHERE d.departmentId = :departmentId AND d.active = true")
    List<WorkflowDelegation> findActiveByDepartment(@Param("departmentId") UUID departmentId);
}
