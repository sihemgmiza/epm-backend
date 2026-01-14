package com.epm.career.dto;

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
public class FiliereDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private Boolean isActive;
    private Integer displayOrder;
    private String iconName;
    private String colorCode;
    private Integer ladderCount;
    private List<LadderSummaryDTO> ladders;
}
