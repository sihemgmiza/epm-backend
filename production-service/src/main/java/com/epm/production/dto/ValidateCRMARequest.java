package com.epm.production.dto;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ValidateCRMARequest {
    private String comment;
}
