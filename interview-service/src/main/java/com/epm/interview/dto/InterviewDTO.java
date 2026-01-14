package com.epm.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewDTO {
    private UUID id;
    private UUID campaignId;
    private String campaignName;
    private UUID templateId;
    private String templateName;
    private UUID employeeId;
    private String employeeName;
    private UUID managerId;
    private String managerName;
    private LocalDateTime scheduledDate;
    private LocalDateTime actualDate;
    private String status;
    private Boolean employeePreparationCompleted;
    private Boolean managerPreparationCompleted;
    private Integer overallRating;
    private String managerComments;
    private String employeeComments;
    private String actionPlan;
    private List<ResponseDTO> responses;
    private List<SignatureDTO> signatures;
}
