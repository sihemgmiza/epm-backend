package com.epm.competency.dto;

import lombok.*;

@Data @AllArgsConstructor
public class ImportError {
    private int row;
    private String message;
}
