package com.epm.user.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDTO {
    private UUID id;
    private String username;
    private String email;
    private EmployeeSummaryDTO employee;
    private List<String> roles;
    private List<String> permissions;
    private Map<String, Object> preferences;
    private LocalDateTime lastLogin;
    private Boolean mustChangePassword;
}
