package com.epm.profile.service;

import com.epm.common.exception.*;
import com.epm.profile.dto.*;
import com.epm.profile.entity.*;
import com.epm.profile.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BadgeService {
    
    private final EmployeeBadgeRepository badgeRepository;
    private final BadgeAutoRuleRepository ruleRepository;
    
    @Transactional(readOnly = true)
    public List<EmployeeBadgeDTO> findByEmployeeId(UUID employeeId) {
        return badgeRepository.findByEmployeeIdAndIsActiveTrue(employeeId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public EmployeeBadgeDTO awardBadge(BadgeAwardDTO dto, UUID awardedBy) {
        if (badgeRepository.existsByEmployeeIdAndBadgeCode(dto.getEmployeeId(), dto.getBadgeCode())) {
            throw new DuplicateResourceException("Badge", "employeeId+badgeCode", 
                dto.getEmployeeId() + "+" + dto.getBadgeCode());
        }
        
        BadgeAutoRule rule = ruleRepository.findByBadgeCode(dto.getBadgeCode())
            .orElseThrow(() -> new ResourceNotFoundException("BadgeRule", "badgeCode", dto.getBadgeCode()));
        
        LocalDate expiryDate = dto.getExpiryDate();
        if (expiryDate == null && rule.getExpiryDays() != null) {
            expiryDate = LocalDate.now().plusDays(rule.getExpiryDays());
        }
        
        EmployeeBadge badge = EmployeeBadge.builder()
            .employeeId(dto.getEmployeeId())
            .badgeCode(dto.getBadgeCode())
            .badgeName(rule.getBadgeName())
            .badgeType(rule.getBadgeType())
            .badgeLevel(rule.getBadgeLevel())
            .description(rule.getDescription())
            .iconUrl(rule.getIconUrl())
            .awardedDate(LocalDate.now())
            .awardedBy(awardedBy)
            .expiryDate(expiryDate)
            .isActive(true)
            .metadata(dto.getMetadata())
            .build();
        
        EmployeeBadge saved = badgeRepository.save(badge);
        log.info("Awarded badge {} to employee {}", dto.getBadgeCode(), dto.getEmployeeId());
        return mapToDTO(saved);
    }
    
    @Transactional
    public void revokeBadge(UUID badgeId) {
        EmployeeBadge badge = badgeRepository.findById(badgeId)
            .orElseThrow(() -> new ResourceNotFoundException("Badge", "id", badgeId));
        
        badge.setIsActive(false);
        badgeRepository.save(badge);
        log.info("Revoked badge: {}", badgeId);
    }
    
    @Transactional(readOnly = true)
    public List<BadgeRuleDTO> getAllRules() {
        return ruleRepository.findByIsActiveTrue().stream()
            .map(this::mapRuleToDTO)
            .collect(Collectors.toList());
    }
    
    private EmployeeBadgeDTO mapToDTO(EmployeeBadge badge) {
        return EmployeeBadgeDTO.builder()
            .id(badge.getId())
            .employeeId(badge.getEmployeeId())
            .badgeCode(badge.getBadgeCode())
            .badgeName(badge.getBadgeName())
            .badgeType(badge.getBadgeType())
            .badgeLevel(badge.getBadgeLevel())
            .description(badge.getDescription())
            .iconUrl(badge.getIconUrl())
            .awardedDate(badge.getAwardedDate())
            .awardedBy(badge.getAwardedBy())
            .expiryDate(badge.getExpiryDate())
            .isActive(badge.getIsActive())
            .isExpired(badge.isExpired())
            .metadata(badge.getMetadata())
            .build();
    }
    
    private BadgeRuleDTO mapRuleToDTO(BadgeAutoRule rule) {
        return BadgeRuleDTO.builder()
            .id(rule.getId())
            .badgeCode(rule.getBadgeCode())
            .badgeName(rule.getBadgeName())
            .badgeType(rule.getBadgeType())
            .badgeLevel(rule.getBadgeLevel())
            .description(rule.getDescription())
            .iconUrl(rule.getIconUrl())
            .triggerConditions(rule.getTriggerConditions())
            .isActive(rule.getIsActive())
            .expiryDays(rule.getExpiryDays())
            .build();
    }
}
