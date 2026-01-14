package com.epm.user.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private List<String> permissions;
    private Boolean isSystem;
    private Boolean isActive;
    private Integer userCount;
}
