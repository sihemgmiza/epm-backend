package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TalentPoolMemberDTO {
    private UUID id;
    private UUID poolId;
    private UUID employeeId;
    private String employeeName;
    private String currentRole;
    private String department;
    private LocalDate addedDate;
    private UUID addedBy;
    private String addedByName;
    private String nominationReason;
    private String status;
    private LocalDate exitDate;
    private String exitReason;
    private Map<String, Object> developmentPlan;
    private String notes;
}
