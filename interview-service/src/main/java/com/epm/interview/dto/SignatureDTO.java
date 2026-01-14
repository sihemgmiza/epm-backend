package com.epm.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignatureDTO {
    private UUID id;
    private UUID signerId;
    private String signerName;
    private String signerRole;
    private LocalDateTime signedAt;
    private String comments;
}
