package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ActionProgressUpdateDTO {
    private Integer progress;
    private String status;
    private String comment;
    private UUID updatedBy;
    private String evidenceUrl;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private BigDecimal actualCost;
    private Boolean certificationObtained;
    private String certificationName;
    private LocalDate certificationDate;
}
