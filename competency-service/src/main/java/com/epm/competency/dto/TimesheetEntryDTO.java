package com.epm.competency.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TimesheetEntryDTO {
    private Long timesheetId;
    private Long employeeId;
    private String employeeNumber;
    private String employeeName;
    private Long squadId;
    private Long projectId;
    private String projectCode;
    private String projectName;
    private String projectType;
    private Long taskId;
    private String taskName;
    private String activityType;
    private String taskType;
    private LocalDate date;
    private BigDecimal hours;
    private String tags;
    private String description;
    private String internalTaskCategory;
}
