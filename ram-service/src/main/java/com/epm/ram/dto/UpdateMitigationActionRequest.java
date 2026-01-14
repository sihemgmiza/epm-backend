package com.epm.ram.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateMitigationActionRequest {
    private String title;
    private String description;
    private com.epm.ram.entity.MitigationStatus status;
    private UUID assignedTo;
    private LocalDate dueDate;
    private Integer progressPercentage;
    private String notes;
    private String outcome;
    private List<UUID> targetEmployees;
    private Map<String, Object> metadata;
}
