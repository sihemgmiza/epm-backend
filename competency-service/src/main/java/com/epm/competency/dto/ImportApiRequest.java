package com.epm.competency.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ImportApiRequest {
    private List<TimesheetEntryDTO> entries;
    private boolean validateOnly;
}
