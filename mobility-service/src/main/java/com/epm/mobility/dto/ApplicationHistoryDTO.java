package com.epm.mobility.dto;

import com.epm.mobility.entity.ApplicationStatus;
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
public class ApplicationHistoryDTO {
    private UUID id;
    private ApplicationStatus fromStatus;
    private ApplicationStatus toStatus;
    private String changedByName;
    private String comments;
    private LocalDateTime changedAt;
}
