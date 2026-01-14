package com.epm.profile.service;

import com.epm.common.exception.*;
import com.epm.profile.dto.*;
import com.epm.profile.entity.*;
import com.epm.profile.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeSkillService {
    
    private final EmployeeSkillRepository skillRepository;
    private final SkillEvaluationRepository evaluationRepository;
    private final EvaluationGapAlertRepository alertRepository;
    private final EmployeePracticeScoreRepository practiceScoreRepository;
    
    @Transactional(readOnly = true)
    public List<EmployeeSkillDTO> findByEmployeeId(UUID employeeId) {
        return skillRepository.findByEmployeeId(employeeId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public EmployeeSkillDTO findById(UUID id) {
        return skillRepository.findById(id)
            .map(this::mapToDTO)
            .orElseThrow(() -> new ResourceNotFoundException("EmployeeSkill", "id", id));
    }
    
    @Transactional(readOnly = true)
    public Page<EmployeeSkillDTO> search(SkillSearchCriteria criteria, Pageable pageable) {
        return skillRepository.search(
            criteria.getEmployeeId(),
            criteria.getCompetencyId(),
            criteria.getMinLevel(),
            criteria.getMaxLevel(),
            criteria.getIsValidated(),
            criteria.getIsKeySkill(),
            pageable
        ).map(this::mapToDTO);
    }
    
    @Transactional
    public EmployeeSkillDTO create(EmployeeSkillCreateDTO dto) {
        if (skillRepository.existsByEmployeeIdAndCompetencyId(dto.getEmployeeId(), dto.getCompetencyId())) {
            throw new DuplicateResourceException("EmployeeSkill", "employeeId+competencyId", 
                dto.getEmployeeId() + "+" + dto.getCompetencyId());
        }
        
        EmployeeSkill skill = EmployeeSkill.builder()
            .employeeId(dto.getEmployeeId())
            .competencyId(dto.getCompetencyId())
            .declaredLevel(dto.getDeclaredLevel())
            .isKeySkill(dto.getIsKeySkill() != null ? dto.getIsKeySkill() : false)
            .yearsExperience(dto.getYearsExperience())
            .lastUsedDate(dto.getLastUsedDate())
            .evidence(dto.getEvidence())
            .notes(dto.getNotes())
            .build();
        
        EmployeeSkill saved = skillRepository.save(skill);
        log.info("Created employee skill: {} -> competency {}", dto.getEmployeeId(), dto.getCompetencyId());
        return mapToDTO(saved);
    }
    
    @Transactional
    public EmployeeSkillDTO update(UUID id, EmployeeSkillUpdateDTO dto) {
        EmployeeSkill skill = skillRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("EmployeeSkill", "id", id));
        
        if (dto.getDeclaredLevel() != null) skill.setDeclaredLevel(dto.getDeclaredLevel());
        if (dto.getIsKeySkill() != null) skill.setIsKeySkill(dto.getIsKeySkill());
        if (dto.getYearsExperience() != null) skill.setYearsExperience(dto.getYearsExperience());
        if (dto.getLastUsedDate() != null) skill.setLastUsedDate(dto.getLastUsedDate());
        if (dto.getEvidence() != null) skill.setEvidence(dto.getEvidence());
        if (dto.getNotes() != null) skill.setNotes(dto.getNotes());
        
        EmployeeSkill saved = skillRepository.save(skill);
        log.info("Updated employee skill: {}", id);
        return mapToDTO(saved);
    }
    
    @Transactional
    public EmployeeSkillDTO validate(UUID id, SkillValidationDTO dto, UUID validatorId) {
        EmployeeSkill skill = skillRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("EmployeeSkill", "id", id));
        
        Integer previousValidated = skill.getValidatedLevel();
        skill.setValidatedLevel(dto.getValidatedLevel());
        skill.setValidatedBy(validatorId);
        skill.setValidatedAt(LocalDateTime.now());
        skill.setValidationComment(dto.getValidationComment());
        
        EmployeeSkill saved = skillRepository.save(skill);
        
        int gap = Math.abs(skill.getDeclaredLevel() - dto.getValidatedLevel());
        if (gap >= 2) {
            createGapAlert(saved, gap);
        }
        
        log.info("Validated employee skill: {} - level {} -> {}", id, previousValidated, dto.getValidatedLevel());
        return mapToDTO(saved);
    }
    
    @Transactional
    public void delete(UUID id) {
        if (!skillRepository.existsById(id)) {
            throw new ResourceNotFoundException("EmployeeSkill", "id", id);
        }
        skillRepository.deleteById(id);
        log.info("Deleted employee skill: {}", id);
    }
    
    @Transactional(readOnly = true)
    public EmployeeSkillSummaryDTO getEmployeeSummary(UUID employeeId) {
        List<EmployeeSkill> skills = skillRepository.findByEmployeeId(employeeId);
        
        int totalSkills = skills.size();
        int validatedSkills = (int) skills.stream().filter(s -> s.getValidatedLevel() != null).count();
        int keySkills = (int) skills.stream().filter(EmployeeSkill::getIsKeySkill).count();
        int skillsWithGaps = (int) skills.stream()
            .filter(s -> s.getGap() != null && Math.abs(s.getGap()) >= 2)
            .count();
        
        BigDecimal avgDeclared = skillRepository.avgDeclaredLevelByEmployeeId(employeeId);
        BigDecimal avgValidated = skillRepository.avgValidatedLevelByEmployeeId(employeeId);
        
        Map<String, Integer> skillsByLevel = skills.stream()
            .collect(Collectors.groupingBy(
                s -> "Level " + s.getEffectiveLevel(),
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
            ));
        
        return EmployeeSkillSummaryDTO.builder()
            .employeeId(employeeId)
            .totalSkills(totalSkills)
            .validatedSkills(validatedSkills)
            .keySkills(keySkills)
            .skillsWithGaps(skillsWithGaps)
            .avgDeclaredLevel(avgDeclared != null ? avgDeclared.setScale(2, RoundingMode.HALF_UP) : null)
            .avgValidatedLevel(avgValidated != null ? avgValidated.setScale(2, RoundingMode.HALF_UP) : null)
            .skillsByLevel(skillsByLevel)
            .build();
    }
    
    @Transactional(readOnly = true)
    public GapAnalysisDTO analyzeGaps(UUID employeeId) {
        List<EmployeeSkill> skills = skillRepository.findByEmployeeId(employeeId);
        
        List<SkillGapDTO> gaps = skills.stream()
            .filter(s -> s.getValidatedLevel() != null)
            .map(s -> {
                int gap = s.getDeclaredLevel() - s.getValidatedLevel();
                String gapType = gap > 1 ? "OVERESTIMATE" : (gap < -1 ? "UNDERESTIMATE" : "NORMAL");
                
                return SkillGapDTO.builder()
                    .competencyId(s.getCompetencyId())
                    .declaredLevel(s.getDeclaredLevel())
                    .validatedLevel(s.getValidatedLevel())
                    .gap(gap)
                    .gapType(gapType)
                    .recommendation(generateRecommendation(gap, gapType))
                    .build();
            })
            .filter(g -> Math.abs(g.getGap()) > 0)
            .sorted(Comparator.comparingInt(g -> -Math.abs(g.getGap())))
            .collect(Collectors.toList());
        
        int criticalGaps = (int) gaps.stream().filter(g -> Math.abs(g.getGap()) >= 2).count();
        double avgGap = gaps.stream().mapToInt(SkillGapDTO::getGap).average().orElse(0);
        
        return GapAnalysisDTO.builder()
            .employeeId(employeeId)
            .skillGaps(gaps)
            .totalGaps(gaps.size())
            .criticalGaps(criticalGaps)
            .avgGap(BigDecimal.valueOf(avgGap).setScale(2, RoundingMode.HALF_UP))
            .analysisDate(LocalDateTime.now())
            .build();
    }
    
    private void createGapAlert(EmployeeSkill skill, int gap) {
        String alertType = skill.getDeclaredLevel() > skill.getValidatedLevel() ? "OVERESTIMATE" : "UNDERESTIMATE";
        if (gap >= 3) alertType = "CRITICAL_GAP";
        
        EvaluationGapAlert alert = EvaluationGapAlert.builder()
            .employeeSkillId(skill.getId())
            .gapValue(gap)
            .alertType(alertType)
            .alertStatus("ACTIVE")
            .build();
        
        alertRepository.save(alert);
        log.info("Created gap alert for skill {} - gap: {}, type: {}", skill.getId(), gap, alertType);
    }
    
    private String generateRecommendation(int gap, String gapType) {
        if ("OVERESTIMATE".equals(gapType)) {
            return gap >= 3 ? "Formation intensive recommandée" : "Coaching ou mentorat suggéré";
        } else if ("UNDERESTIMATE".equals(gapType)) {
            return "Valorisation des compétences - considérer pour missions avancées";
        }
        return "Niveau cohérent";
    }
    
    private EmployeeSkillDTO mapToDTO(EmployeeSkill skill) {
        BigDecimal practiceScore = null;
        List<EmployeePracticeScore> scores = practiceScoreRepository
            .findLatestByEmployeeId(skill.getEmployeeId(), PageRequest.of(0, 1));
        if (!scores.isEmpty()) {
            practiceScore = scores.get(0).getPracticeScore();
        }
        
        return EmployeeSkillDTO.builder()
            .id(skill.getId())
            .employeeId(skill.getEmployeeId())
            .competencyId(skill.getCompetencyId())
            .declaredLevel(skill.getDeclaredLevel())
            .validatedLevel(skill.getValidatedLevel())
            .effectiveLevel(skill.getEffectiveLevel())
            .gap(skill.getGap())
            .validatedBy(skill.getValidatedBy())
            .validatedAt(skill.getValidatedAt())
            .validationComment(skill.getValidationComment())
            .isKeySkill(skill.getIsKeySkill())
            .yearsExperience(skill.getYearsExperience())
            .lastUsedDate(skill.getLastUsedDate())
            .evidence(skill.getEvidence())
            .notes(skill.getNotes())
            .practiceScore(practiceScore)
            .createdAt(skill.getCreatedAt())
            .updatedAt(skill.getUpdatedAt())
            .build();
    }
}
