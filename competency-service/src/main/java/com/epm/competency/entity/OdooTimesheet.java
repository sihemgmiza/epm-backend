package com.epm.competency.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "odoo_timesheet")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class OdooTimesheet extends BaseEntity {

    @Column(name = "odoo_id", nullable = false)
    private Long odooId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "odoo_employee_id")
    private Long odooEmployeeId;

    @Column(name = "project_name")
    private String projectName;

    @Column(name = "task_name")
    private String taskName;

    @Column(name = "tag_id")
    private Long tagId;

    @Column(name = "tag_name")
    private String tagName;

    @Column(name = "tag_names")
    private String tagNames;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private BigDecimal hours;

    @Column
    private String description;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "project_code")
    private String projectCode;

    @Column(name = "project_type")
    private String projectType;

    @Column(name = "activity_type")
    private String activityType;

    @Column(name = "task_type")
    private String taskType;

    @Column(name = "internal_task_category")
    private String internalTaskCategory;

    @Column(name = "import_batch_id")
    private UUID importBatchId;

    @Column(name = "task_id")
    private Long taskId;

    @Column(name = "is_processed")
    private Boolean isProcessed = false;
}
