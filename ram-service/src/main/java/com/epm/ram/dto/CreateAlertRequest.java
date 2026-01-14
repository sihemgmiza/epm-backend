package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateAlertRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;
    private UUID ramMatrixId;
    private UUID competencyRiskId;

    @NotNull(message = "Priority is required")
    private String priority;

    private String triggerCondition;
    private Integer thresholdValue;
    private Integer currentValue;
    private LocalDate dueDate;
    private UUID assignedTo;
    private List<UUID> notificationRecipients;
    private Map<String, Object> metadata;
}
