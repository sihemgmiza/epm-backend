package com.epm.pdi.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrainingSessionDTO {
    private UUID id;
    private UUID trainingId;
    private String trainingTitle;
    private String sessionCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private String startTime;
    private String endTime;
    private String location;
    private String virtualLink;
    private String instructorName;
    private String status;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private Integer availableSpots;
    private LocalDate registrationDeadline;
    private Boolean isRegistrationOpen;
    private LocalDateTime createdAt;
}
