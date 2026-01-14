package com.epm.interview.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewCreateDTO {
    private UUID campaignId;

    @NotNull
    private UUID templateId;

    @NotNull
    private UUID employeeId;

    @NotNull
    private UUID managerId;

    private LocalDateTime scheduledDate;
}
