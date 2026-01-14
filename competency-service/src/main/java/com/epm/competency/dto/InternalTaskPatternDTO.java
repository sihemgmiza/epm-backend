package com.epm.competency.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class InternalTaskPatternDTO {
    private UUID id;
    private String pattern;
    private String category;
    private BigDecimal coefficient;
    private boolean isActive;
}
