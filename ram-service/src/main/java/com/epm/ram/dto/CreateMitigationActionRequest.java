package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateMitigationActionRequest {
    @NotNull(message = "Mitigation Plan ID is required")
    private UUID mitigationPlanId;

    private Integer actionOrder;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Action type is required")
    private String actionType;

    private UUID assignedTo;
    private LocalDate startDate;
    private LocalDate dueDate;
    private List<UUID> targetEmployees;
    private Map<String, Object> metadata;
}
