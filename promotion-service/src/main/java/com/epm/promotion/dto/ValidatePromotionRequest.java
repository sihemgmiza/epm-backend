package com.epm.promotion.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ValidatePromotionRequest {
    private String comment;

    private LocalDateTime targetCompletionDate;
}
