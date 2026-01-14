package com.epm.promotion.dto;

import lombok.*;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PromotionsByLadder {
    private UUID ladderId;
    private String ladderName;
    private long count;
    private List<StepTransition> transitions;
}
