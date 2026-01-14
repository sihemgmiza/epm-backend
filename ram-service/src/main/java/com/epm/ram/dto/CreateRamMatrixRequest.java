package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateRamMatrixRequest {
    @NotBlank(message = "Matrix code is required")
    private String matrixCode;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;
    private UUID organizationId;
    private UUID departmentId;

    @DecimalMin("0.0") @DecimalMax("1.0")
    private BigDecimal criticalityWeight;

    @DecimalMin("0.0") @DecimalMax("1.0")
    private BigDecimal rarityWeight;

    @DecimalMin("0.0") @DecimalMax("1.0")
    private BigDecimal impactWeight;

    @DecimalMin("0.0") @DecimalMax("1.0")
    private BigDecimal replacementWeight;

    @DecimalMin("0.0") @DecimalMax("1.0")
    private BigDecimal trendWeight;

    @Min(1) @Max(100)
    private Integer criticalThreshold;

    @Min(1) @Max(100)
    private Integer highThreshold;

    @Min(1) @Max(100)
    private Integer mediumThreshold;

    private LocalDate effectiveDate;
    private LocalDate reviewDate;
    private UUID ownerId;
    private Map<String, Object> metadata;
}
