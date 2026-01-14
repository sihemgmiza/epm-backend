package com.epm.workflow.repository;

import com.epm.workflow.entity.WorkflowHistory;
import com.epm.workflow.enums.WorkflowAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface WorkflowHistoryRepository extends JpaRepository<WorkflowHistory, UUID> {

    List<WorkflowHistory> findByWorkflowInstanceIdOrderByActionDateDesc(UUID workflowInstanceId);

    Page<WorkflowHistory> findByActorId(UUID actorId, Pageable pageable);

    @Query("SELECT h FROM WorkflowHistory h WHERE h.actionDate BETWEEN :startDate AND :endDate ORDER BY h.actionDate DESC")
    Page<WorkflowHistory> findByDateRange(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable);

    @Query("SELECT h FROM WorkflowHistory h WHERE h.workflowInstance.departmentId = :departmentId ORDER BY h.actionDate DESC")
    Page<WorkflowHistory> findByDepartment(@Param("departmentId") UUID departmentId, Pageable pageable);

    @Query("SELECT h.action, COUNT(h) FROM WorkflowHistory h " +
           "WHERE h.actionDate >= :since GROUP BY h.action")
    List<Object[]> countActionsByType(@Param("since") LocalDateTime since);

    List<WorkflowHistory> findBySessionId(UUID sessionId);

    @Query("SELECT h FROM WorkflowHistory h WHERE h.action = :action AND h.actorId = :actorId " +
           "ORDER BY h.actionDate DESC")
    Page<WorkflowHistory> findByActionAndActor(
        @Param("action") WorkflowAction action, 
        @Param("actorId") UUID actorId, 
        Pageable pageable);
}
