package com.epm.user.repository;

import com.epm.user.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("SELECT a FROM AuditLog a WHERE a.recordId = :recordId ORDER BY a.changedAt DESC")
    List<AuditLog> findByRecordId(@Param("recordId") UUID recordId);

    @Query("SELECT a FROM AuditLog a WHERE a.tableName = :tableName ORDER BY a.changedAt DESC")
    Page<AuditLog> findByTableName(@Param("tableName") String tableName, Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE a.changedBy = :userId ORDER BY a.changedAt DESC")
    Page<AuditLog> findByChangedBy(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
        SELECT a FROM AuditLog a
        WHERE (:tableName IS NULL OR a.tableName = :tableName)
        AND (:recordId IS NULL OR a.recordId = :recordId)
        AND (:action IS NULL OR a.action = :action)
        AND (:changedBy IS NULL OR a.changedBy = :changedBy)
        AND (:fromDate IS NULL OR a.changedAt >= :fromDate)
        AND (:toDate IS NULL OR a.changedAt <= :toDate)
        ORDER BY a.changedAt DESC
        """)
    Page<AuditLog> search(@Param("tableName") String tableName,
                          @Param("recordId") UUID recordId,
                          @Param("action") String action,
                          @Param("changedBy") UUID changedBy,
                          @Param("fromDate") LocalDateTime fromDate,
                          @Param("toDate") LocalDateTime toDate,
                          Pageable pageable);

    @Modifying
    @Query("DELETE FROM AuditLog a WHERE a.changedAt < :date")
    int deleteOlderThan(@Param("date") LocalDateTime date);
}
