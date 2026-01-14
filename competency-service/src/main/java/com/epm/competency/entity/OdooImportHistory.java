package com.epm.competency.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "odoo_import_history")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class OdooImportHistory extends BaseEntity {

    @Column(name = "batch_id", nullable = false, unique = true)
    private UUID batchId;

    @Column(name = "import_type", nullable = false)
    private String importType;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "total_records")
    private Integer totalRecords;

    @Column(name = "processed_records")
    private Integer processedRecords;

    @Column(name = "success_count")
    private Integer successCount;

    @Column(name = "error_count")
    private Integer errorCount;

    @Column(name = "error_details")
    @JdbcTypeCode(SqlTypes.JSON)
    private String errorDetails;

    @Column(name = "date_from")
    private LocalDate dateFrom;

    @Column(name = "date_to")
    private LocalDate dateTo;
}
