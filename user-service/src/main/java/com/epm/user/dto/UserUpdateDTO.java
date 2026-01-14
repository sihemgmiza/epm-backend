package com.epm.user.dto;

import jakarta.validation.constraints.Email;
import lombok.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateDTO {
    @Email(message = "Invalid email format")
    private String email;

    private UUID employeeId;

    private Boolean isActive;

    private List<UUID> roleIds;

    private Map<String, Object> preferences;
}
