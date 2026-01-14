package com.epm.promotion.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StepInfo {
    private UUID id;
    private String name;
    private Integer order;
    private String description;
}
