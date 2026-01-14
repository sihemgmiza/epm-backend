package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateTalentPoolRequest {
    private String name;
    private String description;
    private String poolType;
    private String status;
    private Boolean isActive;
}
