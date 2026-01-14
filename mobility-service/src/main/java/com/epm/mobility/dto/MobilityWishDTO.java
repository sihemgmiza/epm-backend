package com.epm.mobility.dto;

import com.epm.mobility.entity.MobilityType;
import com.epm.mobility.entity.TimeHorizon;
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
public class MobilityWishDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private MobilityType mobilityType;
    private TimeHorizon timeHorizon;
    private String geographicPreferences;
    private String functionalPreferences;
    private UUID targetCareerLadderId;
    private String targetCareerLadderName;
    private UUID targetStepId;
    private String targetStepName;
    private String motivations;
    private String constraints;
    private Boolean managerAware;
    private java.time.LocalDate managerDiscussionDate;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
