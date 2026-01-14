package com.epm.common.entity;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Common SysUser definition - NOT an entity.
 * The actual SysUser entity is defined in user-service.
 * This class is kept for reference/shared DTOs only.
 */
@Getter @Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SysUser extends BaseEntity {

    private Employee employee;

    private String username;

    private String passwordHash;

    @Builder.Default
    private String authProvider = "LOCAL";

    private LocalDateTime lastLogin;

    @Builder.Default
    private Integer failedLoginAttempts = 0;

    private LocalDateTime lockedUntil;

    private LocalDateTime passwordChangedAt;

    @Builder.Default
    private Boolean mustChangePassword = false;

    private String refreshTokenHash;

    @Builder.Default
    private Set<SysRole> roles = new HashSet<>();
}
