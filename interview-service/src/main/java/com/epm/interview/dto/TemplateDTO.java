package com.epm.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private String interviewType;
    private Boolean isActive;
    private Integer versionNumber;
    private Boolean requiresManagerValidation;
    private Boolean requiresHrValidation;
    private List<SectionDTO> sections;
}
