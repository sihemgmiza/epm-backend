package com.epm.career.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LadderSummaryDTO {
    private UUID id;
    private String code;
    private String name;
    private Integer stepCount;
    private Integer employeeCount;
}
