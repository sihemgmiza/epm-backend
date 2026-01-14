package com.epm.ram.dto;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AcknowledgeAlertRequest {
    private String notes;
}
