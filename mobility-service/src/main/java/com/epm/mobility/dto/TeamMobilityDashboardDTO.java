package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamMobilityDashboardDTO {
    private UUID managerId;
    private String managerName;
    private Integer teamSize;
    private List<TeamMemberMobilitySummary> teamMembers;
    private List<MobilityApplicationDTO> pendingApprovals;
    private Integer teamMembersWithWishes;
    private Integer teamMembersWithActiveApplications;
    private MobilityTypeSummary mobilityTypeSummary;
}
