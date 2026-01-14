package com.epm.pdi.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrainingRegistrationDTO {
    private UUID id;
    private UUID sessionId;
    private String sessionCode;
    private UUID trainingId;
    private String trainingTitle;
    private UUID employeeId;
    private String employeeName;
    private UUID actionId;
    private String status;
    private LocalDateTime registeredAt;
    private UUID approvedBy;
    private LocalDateTime approvedAt;
    private Boolean attended;
    private Integer completionScore;
    private Boolean certificationObtained;
    private Integer feedbackRating;
    private String feedbackComment;
    private String cancellationReason;
    private LocalDateTime createdAt;
}
