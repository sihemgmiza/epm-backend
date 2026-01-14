package com.epm.mobility.dto;

import com.epm.mobility.entity.MobilityType;
import com.epm.mobility.entity.TimeHorizon;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMobilityWishRequest {
    private MobilityType mobilityType;
    private TimeHorizon timeHorizon;
    private String geographicPreferences;
    private String functionalPreferences;
    private UUID targetCareerLadderId;
    private UUID targetStepId;
    private UUID targetCareerStepId;
    private String motivations;
    private String motivation;
    private String constraints;
    private Boolean managerAware;
    private LocalDate managerDiscussionDate;
    private Boolean active;
    private Boolean isActive;
}
