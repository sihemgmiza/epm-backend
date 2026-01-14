package com.epm.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignCreateDTO {
    @NotBlank
    private String name;

    private String description;

    @NotNull
    private UUID templateId;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    private Map<String, Object> targetCriteria;
    private Integer reminderDaysBefore;
}
