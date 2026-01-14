package com.epm.competency.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetencyDetailDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private UUID domainId;
    private String domainName;
    private String categoryName;
    private Integer maxLevel;
    private Boolean isCritical;
    private Boolean isActive;
    private List<CompetencyLevelDTO> levels;
    private List<TagMappingDTO> tagMappings;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
