package com.epm.profile.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class GapAnalysisDTO {
    private UUID employeeId;
    private String employeeName;
    private List<SkillGapDTO> skillGaps;
    private Integer totalGaps;
    private Integer criticalGaps;
    private BigDecimal avgGap;
    private LocalDateTime analysisDate;
}
