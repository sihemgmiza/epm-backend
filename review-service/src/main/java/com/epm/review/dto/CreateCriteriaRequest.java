package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCriteriaRequest {
    private UUID campaignId;
    private String criteriaName;
    private String name;
    private String description;
    private String category;
    private Integer score;
    private Double weight;
    private Integer displayOrder;
    private String comments;
}
