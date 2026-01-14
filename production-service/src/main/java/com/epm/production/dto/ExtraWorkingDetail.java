package com.epm.production.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ExtraWorkingDetail {
    private UUID employeeId;
    private String employeeName;
    private String department;
    private LocalDateTime date;
    private String dayType;
    private BigDecimal hours;
}
