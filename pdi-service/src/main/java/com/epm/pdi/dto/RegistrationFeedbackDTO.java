package com.epm.pdi.dto;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RegistrationFeedbackDTO {
    private Integer rating;
    private String comment;
}
