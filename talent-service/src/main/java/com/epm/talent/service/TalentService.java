package com.epm.talent.service;

import com.epm.talent.dto.*;
import com.epm.talent.entity.*;
import com.epm.talent.repository.*;
import com.epm.common.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TalentService {

    private final KeyPersonRepository keyPersonRepository;
    private final KeyPersonScoreDetailRepository scoreDetailRepository;
    private final SuccessionPlanRepository successionPlanRepository;
    private final SuccessionCandidateRepository candidateRepository;
    private final RetentionPlanRepository retentionPlanRepository;
    private final KeyPersonAlertRepository alertRepository;

    // 4-Axis Weights (Criticality 35%, Rarity 25%, Impact 25%, Risk 15%)
    private static final BigDecimal CRITICALITY_WEIGHT = new BigDecimal("0.35");
    private static final BigDecimal RARITY_WEIGHT = new BigDecimal("0.25");
    private static final BigDecimal IMPACT_WEIGHT = new BigDecimal("0.25");
    private static final BigDecimal RISK_WEIGHT = new BigDecimal("0.15");

    // ============ KEY PERSON OPERATIONS ============
    
    @Transactional(readOnly = true)
    public List<KeyPersonDTO> getAllKeyPersons() {
        return keyPersonRepository.findAll().stream()
            .map(this::toKeyPersonDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public KeyPersonDTO getKeyPersonById(UUID id) {
        return toKeyPersonDTO(keyPersonRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("KeyPerson", "id", id)));
    }

    @Transactional(readOnly = true)
    public KeyPersonDTO getKeyPersonByEmployeeId(UUID employeeId) {
        return toKeyPersonDTO(keyPersonRepository.findByEmployeeId(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("KeyPerson", "employeeId", employeeId)));
    }

    public KeyPersonDTO identifyKeyPerson(KeyPersonCreateDTO dto) {
        if (keyPersonRepository.existsByEmployeeId(dto.getEmployeeId())) {
            throw new DuplicateResourceException("KeyPerson", "employeeId", dto.getEmployeeId().toString());
        }
        
        KeyPerson kp = KeyPerson.builder()
            .status(KeyPerson.KeyPersonStatus.IDENTIFIED)
            .identifiedDate(LocalDate.now())
            .justification(dto.getJustification())
            .criticalityScore(BigDecimal.ZERO)
            .rarityScore(BigDecimal.ZERO)
            .impactScore(BigDecimal.ZERO)
            .riskScore(BigDecimal.ZERO)
            .globalScore(BigDecimal.ZERO)
            .build();
        
        return toKeyPersonDTO(keyPersonRepository.save(kp));
    }

    public KeyPersonDTO updateScore(UUID keyPersonId, ScoreInputDTO dto) {
        KeyPerson kp = keyPersonRepository.findById(keyPersonId)
            .orElseThrow(() -> new ResourceNotFoundException("KeyPerson", "id", keyPersonId));
        
        KeyPersonScoreDetail.AxisType axis = KeyPersonScoreDetail.AxisType.valueOf(dto.getAxisType());
        
        // Save score detail
        KeyPersonScoreDetail detail = KeyPersonScoreDetail.builder()
            .keyPerson(kp)
            .axisType(axis)
            .score(dto.getScore())
            .assessmentDate(LocalDate.now())
            .criteriaScores(dto.getCriteriaScores())
            .comments(dto.getComments())
            .build();
        
        switch (axis) {
            case CRITICALITY -> { kp.setCriticalityScore(dto.getScore()); detail.setWeightApplied(CRITICALITY_WEIGHT); }
            case RARITY -> { kp.setRarityScore(dto.getScore()); detail.setWeightApplied(RARITY_WEIGHT); }
            case IMPACT -> { kp.setImpactScore(dto.getScore()); detail.setWeightApplied(IMPACT_WEIGHT); }
            case RISK -> { kp.setRiskScore(dto.getScore()); detail.setWeightApplied(RISK_WEIGHT); }
        }
        
        scoreDetailRepository.save(detail);
        
        // Recalculate global score
        kp.setGlobalScore(calculateGlobalScore(kp));
        kp.setLastAssessmentDate(LocalDate.now());
        
        return toKeyPersonDTO(keyPersonRepository.save(kp));
    }

    /**
     * Calculate 4-Axis Global Score
     * Formula: Global = (Criticality * 0.35) + (Rarity * 0.25) + (Impact * 0.25) + (Risk * 0.15)
     */
    public BigDecimal calculateGlobalScore(KeyPerson kp) {
        BigDecimal criticality = kp.getCriticalityScore() != null ? kp.getCriticalityScore() : BigDecimal.ZERO;
        BigDecimal rarity = kp.getRarityScore() != null ? kp.getRarityScore() : BigDecimal.ZERO;
        BigDecimal impact = kp.getImpactScore() != null ? kp.getImpactScore() : BigDecimal.ZERO;
        BigDecimal risk = kp.getRiskScore() != null ? kp.getRiskScore() : BigDecimal.ZERO;
        
        return criticality.multiply(CRITICALITY_WEIGHT)
            .add(rarity.multiply(RARITY_WEIGHT))
            .add(impact.multiply(IMPACT_WEIGHT))
            .add(risk.multiply(RISK_WEIGHT))
            .setScale(2, RoundingMode.HALF_UP);
    }

    public FourAxisScoreDTO calculateFourAxisScore(UUID employeeId) {
        KeyPerson kp = keyPersonRepository.findByEmployeeId(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("KeyPerson", "employeeId", employeeId));
        
        BigDecimal globalScore = calculateGlobalScore(kp);
        String classification = classifyKeyPerson(globalScore);
        
        return FourAxisScoreDTO.builder()
            .criticalityScore(kp.getCriticalityScore())
            .criticalityWeight(CRITICALITY_WEIGHT)
            .rarityScore(kp.getRarityScore())
            .rarityWeight(RARITY_WEIGHT)
            .impactScore(kp.getImpactScore())
            .impactWeight(IMPACT_WEIGHT)
            .riskScore(kp.getRiskScore())
            .riskWeight(RISK_WEIGHT)
            .globalScore(globalScore)
            .classification(classification)
            .build();
    }

    private String classifyKeyPerson(BigDecimal score) {
        if (score.compareTo(new BigDecimal("80")) >= 0) return "CRITICAL";
        if (score.compareTo(new BigDecimal("60")) >= 0) return "HIGH";
        if (score.compareTo(new BigDecimal("40")) >= 0) return "MEDIUM";
        return "LOW";
    }

    public KeyPersonDTO confirmKeyPerson(UUID keyPersonId) {
        KeyPerson kp = keyPersonRepository.findById(keyPersonId)
            .orElseThrow(() -> new ResourceNotFoundException("KeyPerson", "id", keyPersonId));
        
        if (kp.getGlobalScore() == null || kp.getGlobalScore().compareTo(BigDecimal.ZERO) == 0) {
            throw new BusinessRuleException("Cannot confirm Key Person without scores");
        }
        
        kp.setStatus(KeyPerson.KeyPersonStatus.CONFIRMED);
        return toKeyPersonDTO(keyPersonRepository.save(kp));
    }

    // ============ SUCCESSION PLAN OPERATIONS ============
    
    @Transactional(readOnly = true)
    public SuccessionPlanDTO getSuccessionPlan(UUID keyPersonId) {
        SuccessionPlan plan = successionPlanRepository.findByKeyPersonId(keyPersonId)
            .orElseThrow(() -> new ResourceNotFoundException("SuccessionPlan", "keyPersonId", keyPersonId));
        return toSuccessionPlanDTO(plan);
    }

    public SuccessionPlanDTO createSuccessionPlan(SuccessionPlanCreateDTO dto) {
        KeyPerson kp = keyPersonRepository.findById(dto.getKeyPersonId())
            .orElseThrow(() -> new ResourceNotFoundException("KeyPerson", "id", dto.getKeyPersonId()));
        
        if (successionPlanRepository.findByKeyPersonId(dto.getKeyPersonId()).isPresent()) {
            throw new DuplicateResourceException("SuccessionPlan", "keyPersonId", dto.getKeyPersonId().toString());
        }
        
        SuccessionPlan plan = SuccessionPlan.builder()
            .keyPerson(kp)
            .status(SuccessionPlan.PlanStatus.DRAFT)
            .targetDate(dto.getTargetDate())
            .emergencySuccessorId(dto.getEmergencySuccessorId())
            .shortTermSuccessorId(dto.getShortTermSuccessorId())
            .longTermSuccessorId(dto.getLongTermSuccessorId())
            .notes(dto.getNotes())
            .build();
        
        return toSuccessionPlanDTO(successionPlanRepository.save(plan));
    }

    public SuccessionCandidateDTO addSuccessionCandidate(UUID planId, SuccessionCandidateCreateDTO dto) {
        SuccessionPlan plan = successionPlanRepository.findById(planId)
            .orElseThrow(() -> new ResourceNotFoundException("SuccessionPlan", "id", planId));
        
        SuccessionCandidate candidate = SuccessionCandidate.builder()
            .successionPlan(plan)
            .readiness(SuccessionCandidate.ReadinessLevel.valueOf(dto.getReadiness()))
            .readinessScore(dto.getReadinessScore())
            .timeToReadyMonths(dto.getTimeToReadyMonths())
            .priorityRank(dto.getPriorityRank())
            .developmentNeeds(dto.getDevelopmentNeeds())
            .comments(dto.getComments())
            .build();
        
        return toSuccessionCandidateDTO(candidateRepository.save(candidate));
    }

    // ============ RETENTION PLAN OPERATIONS ============
    
    @Transactional(readOnly = true)
    public RetentionPlanDTO getRetentionPlan(UUID keyPersonId) {
        RetentionPlan plan = retentionPlanRepository.findByKeyPersonId(keyPersonId)
            .orElseThrow(() -> new ResourceNotFoundException("RetentionPlan", "keyPersonId", keyPersonId));
        return toRetentionPlanDTO(plan);
    }

    public RetentionPlanDTO createRetentionPlan(RetentionPlanCreateDTO dto) {
        KeyPerson kp = keyPersonRepository.findById(dto.getKeyPersonId())
            .orElseThrow(() -> new ResourceNotFoundException("KeyPerson", "id", dto.getKeyPersonId()));
        
        RetentionPlan plan = RetentionPlan.builder()
            .keyPerson(kp)
            .flightRiskLevel(dto.getFlightRiskLevel())
            .flightRiskScore(dto.getFlightRiskScore())
            .status(RetentionPlan.PlanStatus.DRAFT)
            .retentionActions(dto.getRetentionActions())
            .reviewDate(dto.getReviewDate())
            .notes(dto.getNotes())
            .build();
        
        return toRetentionPlanDTO(retentionPlanRepository.save(plan));
    }

    // ============ ALERTS ============
    
    @Transactional(readOnly = true)
    public List<KeyPersonAlertDTO> getActiveAlerts() {
        return alertRepository.findByIsAcknowledgedFalseOrderBySeverityDescCreatedAtDesc()
            .stream().map(this::toAlertDTO).collect(Collectors.toList());
    }

    public void acknowledgeAlert(UUID alertId, UUID acknowledgedBy) {
        KeyPersonAlert alert = alertRepository.findById(alertId)
            .orElseThrow(() -> new ResourceNotFoundException("Alert", "id", alertId));
        alert.setIsAcknowledged(true);
        alert.setAcknowledgedBy(acknowledgedBy);
        alert.setAcknowledgedAt(LocalDateTime.now());
        alertRepository.save(alert);
    }

    // ============ DASHBOARD ============
    
    @Transactional(readOnly = true)
    public TalentDashboardDTO getDashboard() {
        Map<String, Integer> byStatus = keyPersonRepository.countByStatus().stream()
            .collect(Collectors.toMap(arr -> arr[0].toString(), arr -> ((Long) arr[1]).intValue()));
        Map<String, Integer> byDept = keyPersonRepository.countByDepartment().stream()
            .collect(Collectors.toMap(arr -> (String) arr[0], arr -> ((Long) arr[1]).intValue()));
        
        List<KeyPersonDTO> top10 = keyPersonRepository.findTopKeyPersons(PageRequest.of(0, 10))
            .getContent().stream().map(this::toKeyPersonDTO).collect(Collectors.toList());
        
        List<KeyPersonAlertDTO> alerts = alertRepository.findActiveAlerts(PageRequest.of(0, 10))
            .getContent().stream().map(this::toAlertDTO).collect(Collectors.toList());
        
        return TalentDashboardDTO.builder()
            .totalKeyPersons((int) keyPersonRepository.count())
            .confirmedKeyPersons(byStatus.getOrDefault("CONFIRMED", 0))
            .withSuccessionPlan(keyPersonRepository.countWithSuccessionPlan().intValue())
            .withRetentionPlan(keyPersonRepository.countWithRetentionPlan().intValue())
            .highFlightRisk(retentionPlanRepository.countHighFlightRisk().intValue())
            .averageGlobalScore(keyPersonRepository.findAverageGlobalScore())
            .keyPersonsByDepartment(byDept)
            .keyPersonsByStatus(byStatus)
            .topKeyPersons(top10)
            .activeAlerts(alerts)
            .build();
    }

    // ============ MAPPING ============
    
    private KeyPersonDTO toKeyPersonDTO(KeyPerson e) {
        return KeyPersonDTO.builder()
            .id(e.getId())
            .employeeId(e.getEmployee().getId())
            .employeeName(e.getEmployee().getFirstName() + " " + e.getEmployee().getLastName())
            .employeeMatricule(e.getEmployee().getEmployeeNumber())
            .departmentName(e.getEmployee().getDepartment() != null ? e.getEmployee().getDepartment().getName() : null)
            .jobTitle(e.getEmployee().getJobTitle())
            .criticalityScore(e.getCriticalityScore())
            .rarityScore(e.getRarityScore())
            .impactScore(e.getImpactScore())
            .riskScore(e.getRiskScore())
            .globalScore(e.getGlobalScore())
            .status(e.getStatus().name())
            .identifiedDate(e.getIdentifiedDate())
            .lastAssessmentDate(e.getLastAssessmentDate())
            .identifiedByName(e.getIdentifiedBy() != null ? e.getIdentifiedBy().getFirstName() + " " + e.getIdentifiedBy().getLastName() : null)
            .justification(e.getJustification())
            .scoreDetails(e.getScoreDetails())
            .hasSuccessionPlan(e.getSuccessionPlan() != null)
            .hasRetentionPlan(e.getRetentionPlan() != null)
            .build();
    }

    private SuccessionPlanDTO toSuccessionPlanDTO(SuccessionPlan e) {
        return SuccessionPlanDTO.builder()
            .id(e.getId())
            .keyPersonId(e.getKeyPerson().getId())
            .keyPersonName(e.getKeyPerson().getEmployee().getFirstName() + " " + e.getKeyPerson().getEmployee().getLastName())
            .status(e.getStatus().name())
            .targetDate(e.getTargetDate())
            .emergencySuccessorId(e.getEmergencySuccessorId())
            .shortTermSuccessorId(e.getShortTermSuccessorId())
            .longTermSuccessorId(e.getLongTermSuccessorId())
            .notes(e.getNotes())
            .validatedByName(e.getValidatedBy() != null ? e.getValidatedBy().getFirstName() + " " + e.getValidatedBy().getLastName() : null)
            .validationDate(e.getValidationDate())
            .candidates(e.getCandidates() != null ? e.getCandidates().stream().map(this::toSuccessionCandidateDTO).collect(Collectors.toList()) : null)
            .build();
    }

    private SuccessionCandidateDTO toSuccessionCandidateDTO(SuccessionCandidate e) {
        return SuccessionCandidateDTO.builder()
            .id(e.getId())
            .candidateId(e.getCandidate().getId())
            .candidateName(e.getCandidate().getFirstName() + " " + e.getCandidate().getLastName())
            .readiness(e.getReadiness().name())
            .readinessScore(e.getReadinessScore())
            .timeToReadyMonths(e.getTimeToReadyMonths())
            .priorityRank(e.getPriorityRank())
            .developmentNeeds(e.getDevelopmentNeeds())
            .comments(e.getComments())
            .build();
    }

    private RetentionPlanDTO toRetentionPlanDTO(RetentionPlan e) {
        return RetentionPlanDTO.builder()
            .id(e.getId())
            .keyPersonId(e.getKeyPerson().getId())
            .keyPersonName(e.getKeyPerson().getEmployee().getFirstName() + " " + e.getKeyPerson().getEmployee().getLastName())
            .flightRiskLevel(e.getFlightRiskLevel())
            .flightRiskScore(e.getFlightRiskScore())
            .status(e.getStatus().name())
            .retentionActions(e.getRetentionActions())
            .reviewDate(e.getReviewDate())
            .notes(e.getNotes())
            .build();
    }

    private KeyPersonAlertDTO toAlertDTO(KeyPersonAlert e) {
        return KeyPersonAlertDTO.builder()
            .id(e.getId())
            .keyPersonId(e.getKeyPerson().getId())
            .keyPersonName(e.getKeyPerson().getEmployee().getFirstName() + " " + e.getKeyPerson().getEmployee().getLastName())
            .alertType(e.getAlertType().name())
            .message(e.getMessage())
            .severity(e.getSeverity().name())
            .isAcknowledged(e.getIsAcknowledged())
            .createdAt(e.getCreatedAt())
            .build();
    }
}
