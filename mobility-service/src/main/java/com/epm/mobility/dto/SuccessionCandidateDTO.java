package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuccessionCandidateDTO {
    private UUID employeeId;
    private String employeeName;
    private String currentPosition;
    private BigDecimal readinessScore;
    private String readinessLevel;
    private List<String> developmentNeeds;
    private List<MobilityWishDTO> alignedWishes;
}
