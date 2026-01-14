package com.epm.ram.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateRamMatrixRequest {
    private String name;
    private String description;
    private BigDecimal criticalityWeight;
    private BigDecimal rarityWeight;
    private BigDecimal impactWeight;
    private BigDecimal replacementWeight;
    private BigDecimal trendWeight;
    private Integer criticalThreshold;
    private Integer highThreshold;
    private Integer mediumThreshold;
    private LocalDate reviewDate;
    private UUID ownerId;
    private Map<String, Object> metadata;
}
