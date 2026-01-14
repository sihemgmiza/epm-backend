package com.epm.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SectionCreateDTO {
    @NotBlank
    private String title;

    private String description;

    @NotNull
    private Integer sectionOrder;

    private Boolean isMandatory;
    private BigDecimal weight;
    private List<QuestionCreateDTO> questions;
}
