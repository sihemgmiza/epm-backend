package com.epm.promotion.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GapDetailResponse {
    private UUID competencyId;
    private String competencyName;
    private String category;
    private Integer currentLevel;
    private Integer requiredLevel;
    private Integer gap;
    private boolean critical;
    private String gapIndicator;
}
