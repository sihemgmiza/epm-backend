package com.epm.talent.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SuccessionCandidateCreateDTO {
    @NotNull private UUID candidateId;
    @NotBlank private String readiness;
    private BigDecimal readinessScore;
    private Integer timeToReadyMonths;
    private Integer priorityRank;
    private Map<String, Object> developmentNeeds;
    private String comments;
}
