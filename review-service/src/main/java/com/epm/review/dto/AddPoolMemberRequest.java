package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddPoolMemberRequest {
    private UUID employeeId;
    private UUID addedBy;
    private String reason;
    private String nominationReason;
    private Map<String, Object> developmentPlan;
    private String notes;
}
