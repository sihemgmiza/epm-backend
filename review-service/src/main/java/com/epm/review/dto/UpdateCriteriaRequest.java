package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateCriteriaRequest {
    private String name;
    private String description;
    private String category;
    private Integer score;
    private Double weight;
    private Integer displayOrder;
    private Boolean isActive;
    private String comments;
}
