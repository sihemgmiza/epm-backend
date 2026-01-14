package com.epm.profile.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CertificationCreateDTO {
    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotBlank(message = "Certification name is required")
    @Size(max = 200)
    private String certificationName;

    @NotBlank(message = "Issuing organization is required")
    @Size(max = 200)
    private String issuingOrganization;

    @Size(max = 100)
    private String credentialId;

    @Size(max = 500)
    private String credentialUrl;

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    private LocalDate expiryDate;

    private String documentPath;

    private List<UUID> relatedCompetencies;
}
