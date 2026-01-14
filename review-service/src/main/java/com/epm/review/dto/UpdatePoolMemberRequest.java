package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePoolMemberRequest {
    private String status;
    private Map<String, Object> developmentPlan;
    private String developmentFocus;
    private String notes;
    private Boolean isActive;
}
