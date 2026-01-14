package com.epm.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetentionRiskAnalysisDTO {
    private Integer totalAtRisk;
    private Integer highRisk;
    private Integer mediumRisk;
    private Integer lowRisk;
    private Map<String, Integer> riskByDepartment;
    private List<NineBoxEmployeeDTO> highRiskEmployees;
}
