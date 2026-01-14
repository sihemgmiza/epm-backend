package com.epm.profile.service;

import com.epm.common.exception.*;
import com.epm.profile.dto.*;
import com.epm.profile.entity.*;
import com.epm.profile.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WishService {
    
    private final EmployeeWishRepository wishRepository;
    
    @Transactional(readOnly = true)
    public List<EmployeeWishDTO> findByEmployeeId(UUID employeeId) {
        return wishRepository.findByEmployeeIdOrderByPriorityAsc(employeeId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<EmployeeWishDTO> findActiveByEmployeeId(UUID employeeId) {
        return wishRepository.findActiveByEmployeeId(employeeId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public EmployeeWishDTO create(WishCreateDTO dto) {
        EmployeeWish wish = EmployeeWish.builder()
            .employeeId(dto.getEmployeeId())
            .wishType(WishType.valueOf(dto.getWishType()))
            .targetValue(dto.getTargetValue())
            .priority(dto.getPriority())
            .motivation(dto.getMotivation())
            .targetDate(dto.getTargetDate())
            .status("ACTIVE")
            .build();
        
        EmployeeWish saved = wishRepository.save(wish);
        log.info("Created wish for employee {}: {} - {}", dto.getEmployeeId(), dto.getWishType(), dto.getTargetValue());
        return mapToDTO(saved);
    }
    
    @Transactional
    public EmployeeWishDTO update(UUID id, WishUpdateDTO dto) {
        EmployeeWish wish = wishRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Wish", "id", id));
        
        if (dto.getTargetValue() != null) wish.setTargetValue(dto.getTargetValue());
        if (dto.getPriority() != null) wish.setPriority(dto.getPriority());
        if (dto.getMotivation() != null) wish.setMotivation(dto.getMotivation());
        if (dto.getTargetDate() != null) wish.setTargetDate(dto.getTargetDate());
        if (dto.getStatus() != null) wish.setStatus(dto.getStatus());
        
        EmployeeWish saved = wishRepository.save(wish);
        return mapToDTO(saved);
    }
    
    @Transactional
    public EmployeeWishDTO review(UUID id, WishReviewDTO dto, UUID reviewerId) {
        EmployeeWish wish = wishRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Wish", "id", id));
        
        wish.setStatus(dto.getStatus());
        wish.setManagerComment(dto.getManagerComment());
        wish.setReviewedBy(reviewerId);
        wish.setReviewedAt(LocalDateTime.now());
        
        EmployeeWish saved = wishRepository.save(wish);
        log.info("Reviewed wish {} - status: {}", id, dto.getStatus());
        return mapToDTO(saved);
    }
    
    private EmployeeWishDTO mapToDTO(EmployeeWish wish) {
        return EmployeeWishDTO.builder()
            .id(wish.getId())
            .employeeId(wish.getEmployeeId())
            .wishType(wish.getWishType().name())
            .targetValue(wish.getTargetValue())
            .priority(wish.getPriority())
            .motivation(wish.getMotivation())
            .targetDate(wish.getTargetDate())
            .status(wish.getStatus())
            .managerComment(wish.getManagerComment())
            .reviewedBy(wish.getReviewedBy())
            .reviewedAt(wish.getReviewedAt())
            .createdAt(wish.getCreatedAt())
            .updatedAt(wish.getUpdatedAt())
            .build();
    }
}
