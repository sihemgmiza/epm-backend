package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTalentPoolRequest {
    private String name;
    private String description;
    private String poolType;
    private Map<String, Object> eligibilityCriteria;
    private Integer targetSize;
    private UUID organizationId;
}
