package com.epm.profile.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeWishDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String wishType;
    private String targetValue;
    private Integer priority;
    private String motivation;
    private LocalDate targetDate;
    private String status;
    private String managerComment;
    private UUID reviewedBy;
    private String reviewedByName;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
