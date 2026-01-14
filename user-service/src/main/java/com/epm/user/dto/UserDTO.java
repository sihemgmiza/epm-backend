package com.epm.user.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private UUID id;
    private String username;
    private String email;
    private EmployeeSummaryDTO employee;
    private Boolean isActive;
    private Boolean isLdapUser;
    private LocalDateTime lastLogin;
    private Boolean mustChangePassword;
    private List<RoleDTO> roles;
    private Map<String, Object> preferences;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
