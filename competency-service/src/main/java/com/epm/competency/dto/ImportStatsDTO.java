package com.epm.competency.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ImportStatsDTO {
    private int totalImportedLast30Days;
    private int totalTimesheets;
    private int uniqueEmployees;
    private int uniqueTags;
    private int unmappedTags;
    private LocalDateTime lastImportDate;
    private String lastImportStatus;
}
