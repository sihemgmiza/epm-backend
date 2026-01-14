package com.epm.user.service;

import com.epm.common.exception.DuplicateResourceException;
import com.epm.common.exception.ResourceNotFoundException;
import com.epm.user.dto.RoleCreateDTO;
import com.epm.user.dto.RoleDTO;
import com.epm.user.dto.RoleUpdateDTO;
import com.epm.user.entity.SysRole;
import com.epm.user.repository.SysRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleService {

    private final SysRoleRepository roleRepository;

    @Transactional(readOnly = true)
    public List<RoleDTO> findAll() {
        return roleRepository.findAllActive().stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<RoleDTO> search(String search, Pageable pageable) {
        return roleRepository.search(search, pageable).map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public RoleDTO findById(UUID id) {
        return roleRepository.findByIdWithUsers(id)
            .map(this::mapToDTO)
            .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
    }

    @Transactional
    public RoleDTO create(RoleCreateDTO dto) {
        if (roleRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Role", "code", dto.getCode());
        }

        SysRole role = SysRole.builder()
            .code(dto.getCode())
            .name(dto.getName())
            .description(dto.getDescription())
            .permissions(dto.getPermissions())
            .isActive(true)
            .build();

        SysRole saved = roleRepository.save(role);
        log.info("Created role: {}", saved.getCode());
        return mapToDTO(saved);
    }

    @Transactional
    public RoleDTO update(UUID id, RoleUpdateDTO dto) {
        SysRole role = roleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));

        if (dto.getName() != null) {
            role.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            role.setDescription(dto.getDescription());
        }
        if (dto.getPermissions() != null) {
            role.setPermissions(dto.getPermissions());
        }
        if (dto.getIsActive() != null) {
            role.setIsActive(dto.getIsActive());
        }

        SysRole saved = roleRepository.save(role);
        log.info("Updated role: {}", saved.getCode());
        return mapToDTO(saved);
    }

    private RoleDTO mapToDTO(SysRole role) {
        return RoleDTO.builder()
            .id(role.getId())
            .code(role.getCode())
            .name(role.getName())
            .description(role.getDescription())
            .permissions(role.getPermissions())
            .isSystem(role.getIsSystem())
            .isActive(role.getIsActive())
            .userCount(role.getUsers() != null ? role.getUsers().size() : 0)
            .build();
    }
}
