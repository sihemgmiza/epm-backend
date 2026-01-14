package com.epm.user.service;

import com.epm.common.exception.DuplicateResourceException;
import com.epm.common.exception.ResourceNotFoundException;
import com.epm.common.exception.ValidationException;
import com.epm.user.dto.*;
import com.epm.user.entity.Employee;
import com.epm.user.entity.SysRole;
import com.epm.user.entity.SysUser;
import com.epm.user.repository.EmployeeRepository;
import com.epm.user.repository.SysRoleRepository;
import com.epm.user.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Page<UserDTO> findAll(String search, Boolean isActive, Pageable pageable) {
        return userRepository.search(search, isActive, pageable)
            .map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public UserDTO findById(UUID id) {
        return userRepository.findByIdWithRoles(id)
            .map(this::mapToDTO)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    @Transactional(readOnly = true)
    public UserDTO findByUsername(String username) {
        return userRepository.findByUsernameWithRoles(username)
            .map(this::mapToDTO)
            .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    @Transactional
    public UserDTO create(UserCreateDTO dto) {
        // Validate unique constraints
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException("User", "username", dto.getUsername());
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("User", "email", dto.getEmail());
        }

        SysUser user = SysUser.builder()
            .username(dto.getUsername())
            .email(dto.getEmail())
            .passwordHash(passwordEncoder.encode(dto.getPassword()))
            .isActive(true)
            .isLdapUser(dto.getIsLdapUser())
            .mustChangePassword(true)
            .build();

        // Set employee if provided
        if (dto.getEmployeeId() != null) {
            Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", dto.getEmployeeId()));
            user.setEmployee(employee);
        }

        // Set roles
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            dto.getRoleIds().forEach(roleId -> {
                SysRole role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "id", roleId));
                user.addRole(role);
            });
        }

        SysUser saved = userRepository.save(user);
        log.info("Created user: {}", saved.getUsername());
        return mapToDTO(saved);
    }

    @Transactional
    public UserDTO update(UUID id, UserUpdateDTO dto) {
        SysUser user = userRepository.findByIdWithRoles(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (dto.getEmail() != null && !dto.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new DuplicateResourceException("User", "email", dto.getEmail());
            }
            user.setEmail(dto.getEmail());
        }

        if (dto.getIsActive() != null) {
            user.setIsActive(dto.getIsActive());
        }

        if (dto.getEmployeeId() != null) {
            Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", dto.getEmployeeId()));
            user.setEmployee(employee);
        }

        if (dto.getRoleIds() != null) {
            // Clear existing roles and add new ones
            new HashSet<>(user.getRoles()).forEach(user::removeRole);
            dto.getRoleIds().forEach(roleId -> {
                SysRole role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "id", roleId));
                user.addRole(role);
            });
        }

        if (dto.getPreferences() != null) {
            user.setPreferences(dto.getPreferences());
        }

        SysUser saved = userRepository.save(user);
        log.info("Updated user: {}", saved.getUsername());
        return mapToDTO(saved);
    }

    @Transactional
    public void changePassword(UUID userId, PasswordChangeDTO dto) {
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new ValidationException("Passwords do not match");
        }

        SysUser user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPasswordHash())) {
            throw new ValidationException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setMustChangePassword(false);
        userRepository.save(user);

        log.info("Password changed for user: {}", user.getUsername());
    }

    @Transactional
    public void resetPassword(UUID userId, PasswordResetDTO dto) {
        SysUser user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setMustChangePassword(dto.getMustChangePassword());
        user.resetFailedAttempts();
        userRepository.save(user);

        log.info("Password reset for user: {}", user.getUsername());
    }

    @Transactional
    public void delete(UUID id) {
        SysUser user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setIsActive(false);
        userRepository.save(user);
        log.info("Deactivated user: {}", user.getUsername());
    }

    private UserDTO mapToDTO(SysUser user) {
        UserDTO.UserDTOBuilder builder = UserDTO.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .isActive(user.getIsActive())
            .isLdapUser(user.getIsLdapUser())
            .lastLogin(user.getLastLogin())
            .mustChangePassword(user.getMustChangePassword())
            .preferences(user.getPreferences())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt());

        if (user.getEmployee() != null) {
            builder.employee(EmployeeSummaryDTO.builder()
                .id(user.getEmployee().getId())
                .employeeCode(user.getEmployee().getEmployeeCode())
                .firstName(user.getEmployee().getFirstName())
                .lastName(user.getEmployee().getLastName())
                .fullName(user.getEmployee().getFullName())
                .email(user.getEmployee().getEmail())
                .jobTitle(user.getEmployee().getJobTitle())
                .build());
        }

        builder.roles(user.getRoles().stream()
            .map(r -> RoleDTO.builder()
                .id(r.getId())
                .code(r.getCode())
                .name(r.getName())
                .permissions(r.getPermissions())
                .build())
            .collect(Collectors.toList()));

        return builder.build();
    }
}
