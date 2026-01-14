package com.epm.talent.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SuccessionPlanDTO {
    private UUID id;
    private UUID keyPersonId;
    private String keyPersonName;
    private String status;
    private LocalDate targetDate;
    private UUID emergencySuccessorId;
    private String emergencySuccessorName;
    private UUID shortTermSuccessorId;
    private String shortTermSuccessorName;
    private UUID longTermSuccessorId;
    private String longTermSuccessorName;
    private String notes;
    private String validatedByName;
    private LocalDateTime validationDate;
    private List<SuccessionCandidateDTO> candidates;
}
