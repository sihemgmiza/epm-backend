package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NineBoxEmployeeDTO {
    private UUID employeeId;
    private String employeeName;
    private String department;
    private String jobTitle;
    private String performanceRating;
    private String potentialRating;
    private String retentionRisk;
    private String promotionReadiness;
}
