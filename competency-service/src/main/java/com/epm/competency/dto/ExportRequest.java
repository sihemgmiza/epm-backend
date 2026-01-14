package com.epm.competency.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ExportRequest {
    private String format;
    private String scope;
    private UUID scopeId;
    private LocalDate fromDate;
    private LocalDate toDate;
    private List<String> sections;
}
