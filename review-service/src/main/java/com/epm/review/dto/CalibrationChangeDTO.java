package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalibrationChangeDTO {
    private UUID id;
    private UUID sessionId;
    private UUID assessmentId;
    private UUID employeeId;
    private String employeeName;
    private String originalPerformance;
    private String calibratedPerformance;
    private String originalPotential;
    private String calibratedPotential;
    private String originalNineBox;
    private String calibratedNineBox;
    private String justification;
    private UUID changedBy;
    private String changedByName;
    private LocalDateTime changedAt;
}
