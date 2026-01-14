package com.epm.interview.dto;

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
public class CampaignDTO {
    private UUID id;
    private String name;
    private String description;
    private UUID templateId;
    private String templateName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Map<String, Object> targetCriteria;
    private Integer targetCount;
    private Integer completedCount;
    private Integer progressPercent;
    private Integer reminderDaysBefore;
}
