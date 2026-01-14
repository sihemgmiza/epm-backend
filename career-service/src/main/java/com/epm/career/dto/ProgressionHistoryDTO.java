package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressionHistoryDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private UUID fromStepId;
    private String fromStepName;
    private UUID toStepId;
    private String toStepName;
    private LocalDate progressionDate;
    private String progressionType;
    private String justification;
    private UUID validatedById;
    private String validatedByName;
    private LocalDateTime validationDate;
    private Map<String, Object> scoresSnapshot;
}
