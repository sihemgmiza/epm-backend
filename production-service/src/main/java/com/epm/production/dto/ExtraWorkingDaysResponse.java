package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ExtraWorkingDaysResponse {
    private String periodLabel;
    private Integer totalExtraDays;
    private BigDecimal totalExtraHours;
    private BigDecimal percentageOfCapacity;
    private List<ExtraWorkingDetail> details;
    private boolean alertTriggered;
    private String alertMessage;
}
