package com.epm.ram.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MitigationActionDTO {
    private UUID id;
    private UUID planId;
    private UUID mitigationPlanId;
    private Integer actionOrder;
    private String title;
    private String description;
    private String actionType;
    private String status;
    private UUID assignedTo;
    private String assignedToName;
    private LocalDate startDate;
    private LocalDate dueDate;
    private LocalDate completedDate;
    private Integer progressPercentage;
    private String notes;
    private String outcome;
    private List<UUID> targetEmployees;
    private Integer targetEmployeesCount;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private Boolean isOverdue;
}
