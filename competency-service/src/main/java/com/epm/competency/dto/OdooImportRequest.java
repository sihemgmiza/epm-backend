package com.epm.competency.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OdooImportRequest {
    @NotNull
    private LocalDate dateFrom;

    @NotNull
    private LocalDate dateTo;

    private List<Long> departmentIds;
    private Boolean forceReimport = false;
}
