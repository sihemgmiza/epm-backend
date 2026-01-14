package com.epm.workflow.repository;

import com.epm.workflow.entity.WorkflowInstance;
import com.epm.workflow.enums.MatrixType;
import com.epm.workflow.enums.WorkflowStatus;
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
public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, UUID> {

    Optional<WorkflowInstance> findByWorkflowCode(String workflowCode);

    Optional<WorkflowInstance> findByEntityTypeAndEntityIdAndStatusNot(
        String entityType, UUID entityId, WorkflowStatus status);

    Page<WorkflowInstance> findByStatus(WorkflowStatus status, Pageable pageable);

    Page<WorkflowInstance> findByMatrixTypeAndStatus(MatrixType matrixType, WorkflowStatus status, Pageable pageable);

    @Query("SELECT w FROM WorkflowInstance w WHERE w.currentValidatorId = :validatorId AND w.status IN :statuses")
    Page<WorkflowInstance> findPendingForValidator(
        @Param("validatorId") UUID validatorId, 
        @Param("statuses") List<WorkflowStatus> statuses, 
        Pageable pageable);

    @Query("SELECT w FROM WorkflowInstance w WHERE w.initiatedBy = :userId")
    Page<WorkflowInstance> findByInitiator(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT w FROM WorkflowInstance w WHERE w.departmentId = :departmentId AND w.status IN :statuses")
    Page<WorkflowInstance> findByDepartmentAndStatuses(
        @Param("departmentId") UUID departmentId, 
        @Param("statuses") List<WorkflowStatus> statuses, 
        Pageable pageable);

    @Query("SELECT w FROM WorkflowInstance w WHERE w.deadline < :deadline AND w.status IN :statuses")
    List<WorkflowInstance> findOverdueWorkflows(
        @Param("deadline") LocalDateTime deadline, 
        @Param("statuses") List<WorkflowStatus> statuses);

    @Query("SELECT w FROM WorkflowInstance w WHERE w.status IN :statuses AND " +
           "w.lastReminderSentAt IS NULL OR w.lastReminderSentAt < :reminderThreshold")
    List<WorkflowInstance> findWorkflowsNeedingReminder(
        @Param("statuses") List<WorkflowStatus> statuses,
        @Param("reminderThreshold") LocalDateTime reminderThreshold);

    @Query("SELECT COUNT(w) FROM WorkflowInstance w WHERE w.status = :status")
    long countByStatus(@Param("status") WorkflowStatus status);

    @Query("SELECT w.status, COUNT(w) FROM WorkflowInstance w WHERE w.departmentId = :departmentId GROUP BY w.status")
    List<Object[]> countByStatusGroupedByDepartment(@Param("departmentId") UUID departmentId);

    @Query(value = "SELECT AVG(EXTRACT(EPOCH FROM (w.completed_at - w.initiated_at))/86400) " +
           "FROM workflow_instance w WHERE w.status = 'VALIDATED' AND w.completed_at IS NOT NULL", nativeQuery = true)
    Double getAverageCompletionTimeInDays();

    @Query("SELECT w FROM WorkflowInstance w WHERE w.escalated = false AND w.deadline < :now AND w.status IN :statuses")
    List<WorkflowInstance> findWorkflowsToEscalate(
        @Param("now") LocalDateTime now, 
        @Param("statuses") List<WorkflowStatus> statuses);
}
