package com.epm.competency.repository;

import com.epm.competency.entity.ImportBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ImportBatchRepository extends JpaRepository<ImportBatch, UUID> {

    @Query("SELECT b FROM ImportBatch b ORDER BY b.startedAt DESC")
    List<ImportBatch> findRecentBatches(int limit);

    List<ImportBatch> findByStatusOrderByStartedAtDesc(String status);

    @Query("SELECT b FROM ImportBatch b WHERE b.startedAt >= :since ORDER BY b.startedAt DESC")
    List<ImportBatch> findSince(@Param("since") LocalDateTime since);
}
