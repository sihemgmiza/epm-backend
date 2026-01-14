package com.epm.mobility.dto;

import com.epm.mobility.entity.MobilityType;
import com.epm.mobility.entity.TimeHorizon;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamMemberMobilitySummary {
    private UUID employeeId;
    private String employeeName;
    private String currentPosition;
    private Integer activeWishes;
    private Integer activeApplications;
    private MobilityType preferredMobilityType;
    private TimeHorizon timeHorizon;
    private Boolean managerAware;
}
