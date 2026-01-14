package com.epm.promotion.dto;

import lombok.*;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PromotionHistoryResponse {
    private UUID employeeId;
    private String employeeName;
    private List<PromotionSummary> promotions;
    private int totalPromotions;
    private int completedPromotions;
}
