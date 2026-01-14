package com.epm.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionCreateDTO {
    @NotBlank
    private String question;

    @NotNull
    private Integer questionOrder;

    @NotBlank
    private String questionType;

    private Boolean isMandatory;
    private Map<String, Object> options;
    private Integer minValue;
    private Integer maxValue;
    private String helpText;
}
