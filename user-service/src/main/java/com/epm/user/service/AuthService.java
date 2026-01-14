package com.epm.user.service;

import com.epm.common.exception.UnauthorizedException;
import com.epm.common.security.JwtTokenProvider;
import com.epm.common.security.UserPrincipal;
import com.epm.user.dto.*;
import com.epm.user.entity.RefreshToken;
import com.epm.user.entity.SysRole;
import com.epm.user.entity.SysUser;
import com.epm.user.repository.RefreshTokenRepository;
import com.epm.user.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final SysUserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public LoginResponseDTO login(LoginRequestDTO request, String ipAddress) {
        SysUser user = userRepository.findByUsernameWithRoles(request.getUsername())
            .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        // Check if account is locked
        if (user.isAccountLocked()) {
            throw new UnauthorizedException("Account is locked. Please try again later.");
        }

        // Validate password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.incrementFailedAttempts();
            userRepository.save(user);
            throw new UnauthorizedException("Invalid username or password");
        }

        // Check if account is active
        if (!user.getIsActive()) {
            throw new UnauthorizedException("Account is disabled");
        }

        // Reset failed attempts and update last login
        user.resetFailedAttempts();
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Build UserPrincipal for token generation
        UserPrincipal userPrincipal = buildUserPrincipal(user);

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(userPrincipal);

        RefreshToken refreshToken = createRefreshToken(user, request.getDeviceInfo(), ipAddress);

        return LoginResponseDTO.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken.getToken())
            .tokenType("Bearer")
            .expiresIn(jwtTokenProvider.getExpirationMs())
            .user(mapToUserDTO(user))
            .build();
    }

    @Transactional
    public TokenRefreshResponseDTO refreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
            .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!refreshToken.isValid()) {
            throw new UnauthorizedException("Refresh token is expired or revoked");
        }

        SysUser user = refreshToken.getUser();

        if (!user.getIsActive()) {
            throw new UnauthorizedException("Account is disabled");
        }

        // Revoke old token
        refreshToken.setRevokedAt(LocalDateTime.now());
        refreshTokenRepository.save(refreshToken);

        // Build UserPrincipal for token generation
        UserPrincipal userPrincipal = buildUserPrincipal(user);

        // Create new tokens
        String newAccessToken = jwtTokenProvider.generateAccessToken(userPrincipal);

        RefreshToken newRefreshToken = createRefreshToken(user, refreshToken.getDeviceInfo(), refreshToken.getIpAddress());

        return TokenRefreshResponseDTO.builder()
            .accessToken(newAccessToken)
            .refreshToken(newRefreshToken.getToken())
            .tokenType("Bearer")
            .expiresIn(jwtTokenProvider.getExpirationMs())
            .build();
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.revokeByToken(refreshToken);
    }

    @Transactional
    public void logoutAll(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    private RefreshToken createRefreshToken(SysUser user, String deviceInfo, String ipAddress) {
        RefreshToken token = RefreshToken.builder()
            .token(UUID.randomUUID().toString())
            .user(user)
            .expiresAt(LocalDateTime.now().plusDays(30))
            .deviceInfo(deviceInfo)
            .ipAddress(ipAddress)
            .build();
        return refreshTokenRepository.save(token);
    }

    private UserDTO mapToUserDTO(SysUser user) {
        return UserDTO.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .isActive(user.getIsActive())
            .isLdapUser(user.getIsLdapUser())
            .lastLogin(user.getLastLogin())
            .mustChangePassword(user.getMustChangePassword())
            .roles(user.getRoles().stream()
                .map(r -> RoleDTO.builder()
                    .id(r.getId())
                    .code(r.getCode())
                    .name(r.getName())
                    .build())
                .collect(Collectors.toList()))
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }

    private UserPrincipal buildUserPrincipal(SysUser user) {
        Set<String> roles = user.getRoles().stream()
            .map(SysRole::getCode)
            .collect(Collectors.toSet());

        Set<String> permissions = user.getRoles().stream()
            .filter(r -> r.getPermissions() != null)
            .flatMap(r -> r.getPermissions().stream())
            .collect(Collectors.toSet());

        String firstName = "";
        String lastName = "";
        UUID employeeId = user.getId();

        if (user.getEmployee() != null) {
            firstName = user.getEmployee().getFirstName();
            lastName = user.getEmployee().getLastName();
            employeeId = user.getEmployee().getId();
        }

        return UserPrincipal.builder()
            .userId(user.getId())
            .employeeId(employeeId)
            .username(user.getUsername())
            .email(user.getEmail())
            .firstName(firstName)
            .lastName(lastName)
            .roles(roles)
            .permissions(permissions)
            .build();
    }
}
