package com.epm.competency.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "import_batch")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ImportBatch extends BaseEntity {

    @Column(name = "filename")
    private String filename;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "total_rows")
    private Integer totalRows;

    @Column(name = "imported_rows")
    private Integer importedRows;

    @Column(name = "skipped_rows")
    private Integer skippedRows;

    @Column(name = "error_rows")
    private Integer errorRows;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "imported_by")
    private UUID importedBy;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}
