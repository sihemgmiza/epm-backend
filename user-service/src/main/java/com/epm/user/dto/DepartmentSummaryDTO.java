package com.epm.user.dto;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentSummaryDTO {
    private UUID id;
    private String deptCode;
    private String deptName;
}
