package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmitApplicationRequest {
    private UUID postingId;
    private String motivationLetter;
    private String resumeUrl;
    private List<String> additionalDocuments;
}
