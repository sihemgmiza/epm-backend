package com.epm.promotion.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateObjectiveRequest {
    @NotNull(message = "Objective ID is required")
    private UUID objectiveId;

    private String title;
    private String objectiveTitle;

    private String description;
    private String objectiveDescription;

    private LocalDate targetDate;

    private Integer targetLevel;

    private Integer progressPercentage;

    private String comment;

    // Alias methods for compatibility
    public String getObjectiveTitle() {
        return objectiveTitle != null ? objectiveTitle : title;
    }

    public String getObjectiveDescription() {
        return objectiveDescription != null ? objectiveDescription : description;
    }
}
