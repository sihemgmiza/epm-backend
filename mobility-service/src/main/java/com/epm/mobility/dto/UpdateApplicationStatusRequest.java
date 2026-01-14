package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateApplicationStatusRequest {
    private String status;
    private String newStatus;
    private String comment;
    private LocalDateTime interviewDate;
    private String interviewLocation;
    private List<UUID> interviewers;
    private String interviewResult;
    private String interviewFeedback;
    private LocalDate startDate;
}
