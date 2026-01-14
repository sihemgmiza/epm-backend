package com.epm.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewUpdateDTO {
    private LocalDateTime scheduledDate;
    private String status;
    private Integer overallRating;
    private String managerComments;
    private String employeeComments;
    private String actionPlan;
}
