package com.epm.objective.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeyResultDTO {
    private UUID id;
    private UUID objectiveId;
    private String title;
    private String description;
    private String measureType;
    private BigDecimal targetValue;
    private String targetUnit;
    private BigDecimal baselineValue;
    private BigDecimal currentValue;
    private Integer weight;
    private Integer progressPercentage;
    private LocalDate dueDate;
    private String status;
    private Integer sortOrder;
    private List<KeyResultUpdateDTO> recentUpdates;
    private Integer updateCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
