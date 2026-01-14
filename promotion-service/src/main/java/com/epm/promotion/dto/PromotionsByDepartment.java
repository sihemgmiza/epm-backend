package com.epm.promotion.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PromotionsByDepartment {
    private UUID departmentId;
    private String departmentName;
    private long count;
    private long inProgress;
    private long completed;
}
