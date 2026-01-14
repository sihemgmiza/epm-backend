package com.epm.pdi.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrainingSessionCreateDTO {
    private UUID trainingId;
    private String sessionCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private String startTime;
    private String endTime;
    private String location;
    private String virtualLink;
    private String instructorName;
    private Integer maxParticipants;
    private LocalDate registrationDeadline;
}
