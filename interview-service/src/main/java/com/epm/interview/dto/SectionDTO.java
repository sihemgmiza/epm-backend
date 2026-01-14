package com.epm.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SectionDTO {
    private UUID id;
    private String title;
    private String description;
    private Integer sectionOrder;
    private Boolean isMandatory;
    private BigDecimal weight;
    private List<QuestionDTO> questions;
}
