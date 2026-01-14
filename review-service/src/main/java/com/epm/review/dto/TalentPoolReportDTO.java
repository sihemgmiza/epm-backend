package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TalentPoolReportDTO {
    private Integer totalPools;
    private Integer totalMembers;
    private Map<String, Integer> membersByPoolType;
    private Map<String, Integer> membersByStatus;
    private List<TalentPoolDTO> activePools;
}
