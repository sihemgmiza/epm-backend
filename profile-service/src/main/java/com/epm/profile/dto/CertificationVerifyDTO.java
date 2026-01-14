package com.epm.profile.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CertificationVerifyDTO {
    @NotBlank(message = "Verification status is required")
    private String verificationStatus;

    private String comment;
}
