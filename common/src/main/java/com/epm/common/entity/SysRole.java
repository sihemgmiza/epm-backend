package com.epm.common.entity;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * Common SysRole definition - NOT an entity.
 * The actual SysRole entity is defined in user-service.
 * This class is kept for reference/shared DTOs only.
 */
@Getter @Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SysRole extends BaseEntity {

    private String code;

    private String name;

    private String description;

    private List<String> permissions;

    @Builder.Default
    private Boolean isSystem = false;
}
