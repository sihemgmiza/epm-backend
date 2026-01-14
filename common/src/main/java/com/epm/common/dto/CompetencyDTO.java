package com.epm.common.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private UUID domainId;
    private String domainCode;
    private String domainName;
    private UUID categoryId;
    private String categoryCode;
    private String categoryName;
    private String categoryColor;
    private Boolean isCritical;
    private Boolean isRare;
    private Integer complexityLevel;
    private Integer version;
    private String status;
    private LocalDate effectiveDate;
    private LocalDate deprecatedDate;
    private List<CompetencyLevelDTO> levels;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
