package com.epm.talent.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SuccessionCandidateDTO {
    private UUID id;
    private UUID candidateId;
    private String candidateName;
    private String readiness;
    private BigDecimal readinessScore;
    private Integer timeToReadyMonths;
    private Integer priorityRank;
    private Map<String, Object> developmentNeeds;
    private String comments;
}
