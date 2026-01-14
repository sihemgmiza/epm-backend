package com.epm.profile.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeCertificationDTO {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String certificationName;
    private String issuingOrganization;
    private String credentialId;
    private String credentialUrl;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String verificationStatus;
    private UUID verifiedBy;
    private String verifiedByName;
    private LocalDateTime verifiedAt;
    private String documentPath;
    private List<UUID> relatedCompetencies;
    private Boolean isValid;
    private LocalDateTime createdAt;
}
