package com.epm.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionDTO {
    private UUID id;
    private String question;
    private Integer questionOrder;
    private String questionType;
    private Boolean isMandatory;
    private Map<String, Object> options;
    private Integer minValue;
    private Integer maxValue;
    private String helpText;
}
