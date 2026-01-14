package com.epm.user.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleUpdateDTO {
    @Size(max = 100, message = "Role name cannot exceed 100 characters")
    private String name;

    private String description;

    private List<String> permissions;

    private Boolean isActive;
}
