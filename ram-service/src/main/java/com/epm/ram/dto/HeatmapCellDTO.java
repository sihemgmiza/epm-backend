package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class HeatmapCellDTO {
    private UUID competencyId;
    private String competencyName;
    private String category;
    private BigDecimal riskScore;
    private String riskLevel;
    private Integer holdersCount;
    private Integer keyPersonsCount;
    private String color;
    private Integer row;
    private Integer column;
}
