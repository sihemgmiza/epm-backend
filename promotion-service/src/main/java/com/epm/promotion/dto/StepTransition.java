package com.epm.promotion.dto;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StepTransition {
    private String fromStep;
    private String toStep;
    private long count;
}
