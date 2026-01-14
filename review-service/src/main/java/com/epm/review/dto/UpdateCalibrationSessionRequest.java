package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateCalibrationSessionRequest {
    private String name;
    private String description;
    private LocalDateTime scheduledDate;
    private String status;
    private List<UUID> participantIds;
    private String notes;
}
