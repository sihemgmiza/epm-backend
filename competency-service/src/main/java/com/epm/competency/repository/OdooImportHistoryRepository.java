package com.epm.competency.repository;

import com.epm.competency.entity.OdooImportHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OdooImportHistoryRepository extends JpaRepository<OdooImportHistory, UUID> {
    Optional<OdooImportHistory> findByBatchId(UUID batchId);
    List<OdooImportHistory> findByStatusOrderByStartedAtDesc(String status);

    @Query("SELECT h FROM OdooImportHistory h ORDER BY h.startedAt DESC")
    Page<OdooImportHistory> findRecentImports(Pageable pageable);

    @Query("SELECT h FROM OdooImportHistory h WHERE h.status = 'COMPLETED' ORDER BY h.completedAt DESC")
    Optional<OdooImportHistory> findLastSuccessfulImport();
}
