package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddSuccessionCandidateRequest {
    private UUID candidateId;
    private Integer priority;
    private String readiness;
    private List<String> developmentActions;
    private String strengths;
    private String developmentNeeds;
    private String interestLevel;
    private String mobilityConstraints;
    private UUID mentorId;
    private String notes;
}
