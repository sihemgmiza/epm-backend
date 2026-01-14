package com.epm.ram.service;

import com.epm.ram.dto.*;
import com.epm.ram.entity.*;
import com.epm.ram.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
public class RamService {

    private final RamMatrixRepository matrixRepository;
    private final CompetencyRiskRepository competencyRiskRepository;
    private final RiskHistoryRepository historyRepository;
    private final RiskAlertRepository alertRepository;
    private final MitigationPlanRepository planRepository;
    private final MitigationActionRepository actionRepository;
    private final KeyPersonRiskLinkRepository keyPersonLinkRepository;
    private final RiskScenarioRepository scenarioRepository;

    // ==================== RAM MATRIX MANAGEMENT ====================

    public RamMatrixDTO createMatrix(CreateRamMatrixRequest request) {
        log.info("Creating RAM matrix: {}", request.getName());

        if (matrixRepository.existsByMatrixCode(request.getMatrixCode())) {
            throw new IllegalArgumentException("Matrix code already exists: " + request.getMatrixCode());
        }

        // Validate weights sum to 1.0
        validateWeights(request.getCriticalityWeight(), request.getRarityWeight(),
                request.getImpactWeight(), request.getReplacementWeight(), request.getTrendWeight());

        RamMatrix matrix = RamMatrix.builder()
                .matrixCode(request.getMatrixCode())
                .name(request.getName())
                .description(request.getDescription())
                .organizationId(request.getOrganizationId())
                .departmentId(request.getDepartmentId())
                .status(RamMatrixStatus.DRAFT)
                .criticalityWeight(request.getCriticalityWeight() != null ? 
                        request.getCriticalityWeight() : new BigDecimal("0.30"))
                .rarityWeight(request.getRarityWeight() != null ? 
                        request.getRarityWeight() : new BigDecimal("0.25"))
                .impactWeight(request.getImpactWeight() != null ? 
                        request.getImpactWeight() : new BigDecimal("0.20"))
                .replacementWeight(request.getReplacementWeight() != null ? 
                        request.getReplacementWeight() : new BigDecimal("0.15"))
                .trendWeight(request.getTrendWeight() != null ? 
                        request.getTrendWeight() : new BigDecimal("0.10"))
                .criticalThreshold(request.getCriticalThreshold() != null ? request.getCriticalThreshold() : 80)
                .highThreshold(request.getHighThreshold() != null ? request.getHighThreshold() : 60)
                .mediumThreshold(request.getMediumThreshold() != null ? request.getMediumThreshold() : 40)
                .effectiveDate(request.getEffectiveDate())
                .reviewDate(request.getReviewDate())
                .ownerId(request.getOwnerId())
                .isActive(true)
                .metadata(request.getMetadata())
                .build();

        matrix = matrixRepository.save(matrix);
        log.info("Created RAM matrix with ID: {}", matrix.getId());
        
        return toMatrixDTO(matrix);
    }

    @CacheEvict(value = "ramMatrices", key = "#matrixId")
    public RamMatrixDTO updateMatrix(UUID matrixId, UpdateRamMatrixRequest request) {
        RamMatrix matrix = matrixRepository.findById(matrixId)
                .orElseThrow(() -> new IllegalArgumentException("Matrix not found: " + matrixId));

        if (request.getName() != null) matrix.setName(request.getName());
        if (request.getDescription() != null) matrix.setDescription(request.getDescription());
        if (request.getReviewDate() != null) matrix.setReviewDate(request.getReviewDate());
        if (request.getOwnerId() != null) matrix.setOwnerId(request.getOwnerId());
        if (request.getMetadata() != null) matrix.setMetadata(request.getMetadata());

        // Update weights if provided
        if (request.getCriticalityWeight() != null || request.getRarityWeight() != null ||
            request.getImpactWeight() != null || request.getReplacementWeight() != null ||
            request.getTrendWeight() != null) {
            
            BigDecimal cw = request.getCriticalityWeight() != null ? 
                    request.getCriticalityWeight() : matrix.getCriticalityWeight();
            BigDecimal rw = request.getRarityWeight() != null ? 
                    request.getRarityWeight() : matrix.getRarityWeight();
            BigDecimal iw = request.getImpactWeight() != null ? 
                    request.getImpactWeight() : matrix.getImpactWeight();
            BigDecimal rpw = request.getReplacementWeight() != null ? 
                    request.getReplacementWeight() : matrix.getReplacementWeight();
            BigDecimal tw = request.getTrendWeight() != null ? 
                    request.getTrendWeight() : matrix.getTrendWeight();
            
            validateWeights(cw, rw, iw, rpw, tw);
            
            matrix.setCriticalityWeight(cw);
            matrix.setRarityWeight(rw);
            matrix.setImpactWeight(iw);
            matrix.setReplacementWeight(rpw);
            matrix.setTrendWeight(tw);
        }

        // Update thresholds
        if (request.getCriticalThreshold() != null) matrix.setCriticalThreshold(request.getCriticalThreshold());
        if (request.getHighThreshold() != null) matrix.setHighThreshold(request.getHighThreshold());
        if (request.getMediumThreshold() != null) matrix.setMediumThreshold(request.getMediumThreshold());

        matrix = matrixRepository.save(matrix);
        
        // Recalculate all risk levels if thresholds changed
        if (request.getCriticalThreshold() != null || request.getHighThreshold() != null || 
            request.getMediumThreshold() != null) {
            recalculateRiskLevels(matrixId);
        }

        return toMatrixDTO(matrix);
    }

    @CacheEvict(value = "ramMatrices", key = "#matrixId")
    public RamMatrixDTO activateMatrix(UUID matrixId) {
        RamMatrix matrix = matrixRepository.findById(matrixId)
                .orElseThrow(() -> new IllegalArgumentException("Matrix not found: " + matrixId));

        if (matrix.getStatus() != RamMatrixStatus.DRAFT && matrix.getStatus() != RamMatrixStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Can only activate matrices in DRAFT or UNDER_REVIEW status");
        }

        matrix.setStatus(RamMatrixStatus.ACTIVE);
        if (matrix.getEffectiveDate() == null) {
            matrix.setEffectiveDate(LocalDate.now());
        }

        matrix = matrixRepository.save(matrix);
        log.info("Activated RAM matrix: {}", matrixId);
        
        return toMatrixDTO(matrix);
    }

    @CacheEvict(value = "ramMatrices", key = "#matrixId")
    public RamMatrixDTO archiveMatrix(UUID matrixId) {
        RamMatrix matrix = matrixRepository.findById(matrixId)
                .orElseThrow(() -> new IllegalArgumentException("Matrix not found: " + matrixId));

        matrix.setStatus(RamMatrixStatus.ARCHIVED);
        matrix.setIsActive(false);

        // Resolve all active alerts
        List<RiskAlert> activeAlerts = alertRepository.findActiveAlertsByMatrix(matrixId);
        for (RiskAlert alert : activeAlerts) {
            alert.setStatus(AlertStatus.CLOSED);
            alert.setResolutionNotes("Matrix archived");
            alert.setResolvedAt(LocalDateTime.now());
        }
        alertRepository.saveAll(activeAlerts);

        matrix = matrixRepository.save(matrix);
        log.info("Archived RAM matrix: {}", matrixId);
        
        return toMatrixDTO(matrix);
    }

    @Cacheable(value = "ramMatrices", key = "#matrixId")
    @Transactional(readOnly = true)
    public RamMatrixDTO getMatrix(UUID matrixId) {
        return matrixRepository.findById(matrixId)
                .map(this::toMatrixDTO)
                .orElseThrow(() -> new IllegalArgumentException("Matrix not found: " + matrixId));
    }

    @Transactional(readOnly = true)
    public Page<RamMatrixDTO> getMatrices(UUID organizationId, UUID departmentId, Pageable pageable) {
        Page<RamMatrix> matrices;
        if (departmentId != null) {
            matrices = matrixRepository.findByDepartmentId(departmentId, pageable);
        } else if (organizationId != null) {
            matrices = matrixRepository.findByOrganizationId(organizationId, pageable);
        } else {
            matrices = matrixRepository.findAll(pageable);
        }
        return matrices.map(this::toMatrixDTO);
    }

    @Transactional(readOnly = true)
    public List<RamMatrixDTO> getActiveMatrices() {
        return matrixRepository.findAllActiveMatrices().stream()
                .map(this::toMatrixDTO)
                .collect(Collectors.toList());
    }

    // ==================== COMPETENCY RISK MANAGEMENT ====================

    public CompetencyRiskDTO addCompetencyRisk(UUID matrixId, CreateCompetencyRiskRequest request) {
        RamMatrix matrix = matrixRepository.findById(matrixId)
                .orElseThrow(() -> new IllegalArgumentException("Matrix not found: " + matrixId));

        // Check if competency already exists in this matrix
        if (competencyRiskRepository.findByRamMatrixIdAndCompetencyId(matrixId, request.getCompetencyId()).isPresent()) {
            throw new IllegalArgumentException("Competency already exists in this matrix");
        }

        CompetencyRisk risk = CompetencyRisk.builder()
                .ramMatrix(matrix)
                .competencyId(request.getCompetencyId())
                .competencyCode(request.getCompetencyCode())
                .competencyName(request.getCompetencyName())
                .criticalityScore(request.getCriticalityScore())
                .rarityScore(request.getRarityScore())
                .impactScore(request.getImpactScore())
                .replacementScore(request.getReplacementScore())
                .trendScore(request.getTrendScore())
                .criticalityJustification(request.getCriticalityJustification())
                .impactJustification(request.getImpactJustification())
                .replacementJustification(request.getReplacementJustification())
                .notes(request.getNotes())
                .hhiIndex(request.getHhiIndex())
                .keyPersonsCount(request.getKeyPersonsCount())
                .holdersCount(request.getHoldersCount())
                .isCriticalCompetency(request.getIsCriticalCompetency() != null ? 
                        request.getIsCriticalCompetency() : false)
                .keyPersonIds(request.getKeyPersonIds())
                .lastAssessedAt(LocalDateTime.now())
                .assessedBy(request.getAssessedBy())
                .nextReviewDate(request.getNextReviewDate() != null ? 
                        request.getNextReviewDate() : LocalDate.now().plusMonths(6))
                .metadata(request.getMetadata())
                .build();

        // Calculate overall risk score and level
        calculateRiskScore(risk, matrix);

        risk = competencyRiskRepository.save(risk);
        
        // Create initial history snapshot
        createHistorySnapshot(risk, "Initial assessment");

        // Check and generate alerts
        checkAndGenerateAlerts(risk, matrix);

        log.info("Added competency risk {} to matrix {}", risk.getCompetencyCode(), matrixId);
        
        return toCompetencyRiskDTO(risk);
    }

    @CacheEvict(value = "competencyRisks", key = "#riskId")
    public CompetencyRiskDTO updateCompetencyRisk(UUID riskId, UpdateCompetencyRiskRequest request) {
        CompetencyRisk risk = competencyRiskRepository.findById(riskId)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));

        // Store previous values for history
        Integer previousOverallScore = risk.getOverallRiskScore() != null ? 
                risk.getOverallRiskScore().intValue() : null;
        RiskLevel previousLevel = risk.getRiskLevel();

        // Update scores if provided
        if (request.getCriticalityScore() != null) risk.setCriticalityScore(request.getCriticalityScore());
        if (request.getRarityScore() != null) risk.setRarityScore(request.getRarityScore());
        if (request.getImpactScore() != null) risk.setImpactScore(request.getImpactScore());
        if (request.getReplacementScore() != null) risk.setReplacementScore(request.getReplacementScore());
        if (request.getTrendScore() != null) risk.setTrendScore(request.getTrendScore());

        // Update justifications
        if (request.getCriticalityJustification() != null) 
            risk.setCriticalityJustification(request.getCriticalityJustification());
        if (request.getImpactJustification() != null) 
            risk.setImpactJustification(request.getImpactJustification());
        if (request.getReplacementJustification() != null) 
            risk.setReplacementJustification(request.getReplacementJustification());
        if (request.getNotes() != null) risk.setNotes(request.getNotes());

        // Update counts
        if (request.getKeyPersonsCount() != null) risk.setKeyPersonsCount(request.getKeyPersonsCount());
        if (request.getHoldersCount() != null) risk.setHoldersCount(request.getHoldersCount());
        if (request.getHhiIndex() != null) risk.setHhiIndex(request.getHhiIndex());
        if (request.getKeyPersonIds() != null) risk.setKeyPersonIds(request.getKeyPersonIds());
        if (request.getIsCriticalCompetency() != null) 
            risk.setIsCriticalCompetency(request.getIsCriticalCompetency());
        if (request.getNextReviewDate() != null) risk.setNextReviewDate(request.getNextReviewDate());

        risk.setLastAssessedAt(LocalDateTime.now());
        risk.setAssessedBy(request.getAssessedBy());

        // Recalculate risk score
        calculateRiskScore(risk, risk.getRamMatrix());

        risk = competencyRiskRepository.save(risk);

        // Create history snapshot if scores changed
        if (previousOverallScore == null || 
            !previousOverallScore.equals(risk.getOverallRiskScore().intValue()) ||
            previousLevel != risk.getRiskLevel()) {
            
            // Determine trend direction
            if (previousOverallScore != null) {
                int current = risk.getOverallRiskScore().intValue();
                if (current > previousOverallScore + 5) {
                    risk.setTrendDirection(TrendDirection.DETERIORATING);
                } else if (current < previousOverallScore - 5) {
                    risk.setTrendDirection(TrendDirection.IMPROVING);
                } else {
                    risk.setTrendDirection(TrendDirection.STABLE);
                }
            }
            
            createHistorySnapshot(risk, request.getChangeReason());
        }

        // Check for alerts
        checkAndGenerateAlerts(risk, risk.getRamMatrix());

        return toCompetencyRiskDTO(risk);
    }

    @Transactional(readOnly = true)
    public CompetencyRiskDTO getCompetencyRisk(UUID riskId) {
        return competencyRiskRepository.findById(riskId)
                .map(this::toCompetencyRiskDTO)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));
    }

    @Transactional(readOnly = true)
    public Page<CompetencyRiskDTO> getCompetencyRisks(UUID matrixId, Pageable pageable) {
        return competencyRiskRepository.findByRamMatrixId(matrixId, pageable)
                .map(this::toCompetencyRiskDTO);
    }

    @Transactional(readOnly = true)
    public List<CompetencyRiskDTO> getTopRisks(UUID matrixId, int limit) {
        return competencyRiskRepository.findTopRisks(matrixId, PageRequest.of(0, limit)).stream()
                .map(this::toCompetencyRiskDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CompetencyRiskDTO> getCriticalRisks(UUID matrixId) {
        return competencyRiskRepository.findByMatrixAndRiskLevel(matrixId, RiskLevel.CRITICAL).stream()
                .map(this::toCompetencyRiskDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CompetencyRiskDTO> getAllCriticalRisks() {
        return competencyRiskRepository.findAllCriticalRisks().stream()
                .map(this::toCompetencyRiskDTO)
                .collect(Collectors.toList());
    }

    public void deleteCompetencyRisk(UUID riskId) {
        CompetencyRisk risk = competencyRiskRepository.findById(riskId)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));

        // Check for active mitigation plans
        List<MitigationPlan> activePlans = planRepository.findByCompetencyRiskId(riskId).stream()
                .filter(p -> p.getStatus() == MitigationStatus.IN_PROGRESS || p.getStatus() == MitigationStatus.PLANNED)
                .collect(Collectors.toList());

        if (!activePlans.isEmpty()) {
            throw new IllegalStateException("Cannot delete risk with active mitigation plans");
        }

        competencyRiskRepository.delete(risk);
        log.info("Deleted competency risk: {}", riskId);
    }

    // ==================== RISK CALCULATION ====================

    private void calculateRiskScore(CompetencyRisk risk, RamMatrix matrix) {
        // Weighted average calculation
        // Score = (Criticality × w1) + (Rarity × w2) + (Impact × w3) + (Replacement × w4) + (Trend × w5)
        
        BigDecimal score = BigDecimal.ZERO;
        
        if (risk.getCriticalityScore() != null) {
            score = score.add(new BigDecimal(risk.getCriticalityScore()).multiply(matrix.getCriticalityWeight()));
        }
        if (risk.getRarityScore() != null) {
            score = score.add(new BigDecimal(risk.getRarityScore()).multiply(matrix.getRarityWeight()));
        }
        if (risk.getImpactScore() != null) {
            score = score.add(new BigDecimal(risk.getImpactScore()).multiply(matrix.getImpactWeight()));
        }
        if (risk.getReplacementScore() != null) {
            score = score.add(new BigDecimal(risk.getReplacementScore()).multiply(matrix.getReplacementWeight()));
        }
        if (risk.getTrendScore() != null) {
            score = score.add(new BigDecimal(risk.getTrendScore()).multiply(matrix.getTrendWeight()));
        }

        risk.setOverallRiskScore(score.setScale(2, RoundingMode.HALF_UP));

        // Determine risk level based on thresholds
        int scoreInt = score.intValue();
        if (scoreInt >= matrix.getCriticalThreshold()) {
            risk.setRiskLevel(RiskLevel.CRITICAL);
        } else if (scoreInt >= matrix.getHighThreshold()) {
            risk.setRiskLevel(RiskLevel.HIGH);
        } else if (scoreInt >= matrix.getMediumThreshold()) {
            risk.setRiskLevel(RiskLevel.MEDIUM);
        } else {
            risk.setRiskLevel(RiskLevel.LOW);
        }
    }

    private void recalculateRiskLevels(UUID matrixId) {
        RamMatrix matrix = matrixRepository.findById(matrixId)
                .orElseThrow(() -> new IllegalArgumentException("Matrix not found: " + matrixId));

        List<CompetencyRisk> risks = competencyRiskRepository.findByRamMatrixId(matrixId);
        for (CompetencyRisk risk : risks) {
            RiskLevel previousLevel = risk.getRiskLevel();
            
            int score = risk.getOverallRiskScore().intValue();
            if (score >= matrix.getCriticalThreshold()) {
                risk.setRiskLevel(RiskLevel.CRITICAL);
            } else if (score >= matrix.getHighThreshold()) {
                risk.setRiskLevel(RiskLevel.HIGH);
            } else if (score >= matrix.getMediumThreshold()) {
                risk.setRiskLevel(RiskLevel.MEDIUM);
            } else {
                risk.setRiskLevel(RiskLevel.LOW);
            }

            if (previousLevel != risk.getRiskLevel()) {
                createHistorySnapshot(risk, "Risk level recalculated due to threshold change");
            }
        }
        competencyRiskRepository.saveAll(risks);
    }

    private void validateWeights(BigDecimal... weights) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal w : weights) {
            if (w != null) {
                sum = sum.add(w);
            }
        }
        
        // Allow for small floating point differences
        if (sum.compareTo(new BigDecimal("0.99")) < 0 || sum.compareTo(new BigDecimal("1.01")) > 0) {
            throw new IllegalArgumentException("Weights must sum to 1.0, current sum: " + sum);
        }
    }

    // ==================== RISK HISTORY ====================

    private void createHistorySnapshot(CompetencyRisk risk, String changeReason) {
        RiskHistory history = RiskHistory.builder()
                .competencyRisk(risk)
                .snapshotDate(LocalDate.now())
                .criticalityScore(risk.getCriticalityScore())
                .rarityScore(risk.getRarityScore())
                .impactScore(risk.getImpactScore())
                .replacementScore(risk.getReplacementScore())
                .trendScore(risk.getTrendScore())
                .overallRiskScore(risk.getOverallRiskScore())
                .riskLevel(risk.getRiskLevel())
                .keyPersonsCount(risk.getKeyPersonsCount())
                .holdersCount(risk.getHoldersCount())
                .hhiIndex(risk.getHhiIndex())
                .changeReason(changeReason)
                .build();

        historyRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<RiskHistoryDTO> getRiskHistory(UUID riskId) {
        return historyRepository.findByCompetencyRiskIdOrderBySnapshotDateDesc(riskId).stream()
                .map(this::toHistoryDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RiskHistoryDTO> getRiskHistoryInRange(UUID riskId, LocalDate startDate, LocalDate endDate) {
        return historyRepository.findHistoryInDateRange(riskId, startDate, endDate).stream()
                .map(this::toHistoryDTO)
                .collect(Collectors.toList());
    }

    // ==================== ALERT MANAGEMENT ====================

    private void checkAndGenerateAlerts(CompetencyRisk risk, RamMatrix matrix) {
        // Generate alert for CRITICAL risks
        if (risk.getRiskLevel() == RiskLevel.CRITICAL) {
            createRiskAlert(risk, matrix, AlertPriority.URGENT,
                    "Critical Risk Alert",
                    String.format("Competency '%s' has reached CRITICAL risk level (score: %.0f)",
                            risk.getCompetencyName(), risk.getOverallRiskScore()));
        }
        // Generate alert for HIGH risks without mitigation plans
        else if (risk.getRiskLevel() == RiskLevel.HIGH) {
            List<MitigationPlan> activePlans = planRepository.findByCompetencyRiskId(risk.getId()).stream()
                    .filter(p -> p.getStatus() == MitigationStatus.IN_PROGRESS || p.getStatus() == MitigationStatus.PLANNED)
                    .collect(Collectors.toList());

            if (activePlans.isEmpty()) {
                createRiskAlert(risk, matrix, AlertPriority.HIGH,
                        "High Risk Without Mitigation",
                        String.format("Competency '%s' has HIGH risk level without any active mitigation plan",
                                risk.getCompetencyName()));
            }
        }

        // Alert for key persons without successors
        if (risk.getKeyPersonsCount() != null && risk.getKeyPersonsCount() > 0) {
            List<KeyPersonRiskLink> keyPersons = keyPersonLinkRepository.findByCompetencyRiskId(risk.getId());
            long withoutSuccessors = keyPersons.stream().filter(kp -> !kp.getHasSuccessor()).count();
            
            if (withoutSuccessors > 0 && (risk.getRiskLevel() == RiskLevel.CRITICAL || risk.getRiskLevel() == RiskLevel.HIGH)) {
                createRiskAlert(risk, matrix, AlertPriority.HIGH,
                        "Key Persons Without Successors",
                        String.format("%d key person(s) for competency '%s' have no identified successors",
                                withoutSuccessors, risk.getCompetencyName()));
            }
        }

        // Alert for high HHI (concentration risk)
        if (risk.getHhiIndex() != null && risk.getHhiIndex().compareTo(new BigDecimal("0.25")) > 0) {
            createRiskAlert(risk, matrix, AlertPriority.MEDIUM,
                    "High Competency Concentration",
                    String.format("Competency '%s' has high concentration risk (HHI: %.4f)",
                            risk.getCompetencyName(), risk.getHhiIndex()));
        }
    }

    private void createRiskAlert(CompetencyRisk risk, RamMatrix matrix, AlertPriority priority,
                                  String title, String description) {
        // Check if similar alert already exists and is active
        List<RiskAlert> existingAlerts = alertRepository.findByCompetencyRiskId(risk.getId());
        boolean alertExists = existingAlerts.stream()
                .anyMatch(a -> a.getTitle().equals(title) && 
                        (a.getStatus() == AlertStatus.ACTIVE || a.getStatus() == AlertStatus.ACKNOWLEDGED));

        if (!alertExists) {
            String alertCode = "ALERT-" + risk.getCompetencyCode() + "-" + 
                    System.currentTimeMillis() % 100000;

            RiskAlert alert = RiskAlert.builder()
                    .alertCode(alertCode)
                    .ramMatrix(matrix)
                    .competencyRisk(risk)
                    .alertType(determineAlertType(title))
                    .title(title)
                    .description(description)
                    .priority(priority)
                    .status(AlertStatus.ACTIVE)
                    .triggeredAt(LocalDateTime.now())
                    .riskScoreAtTrigger(risk.getOverallRiskScore())
                    .riskLevelAtTrigger(risk.getRiskLevel())
                    .escalationLevel(0)
                    .dueDate(calculateAlertDueDate(priority))
                    .build();

            alertRepository.save(alert);
            log.info("Created risk alert: {} for competency {}", alertCode, risk.getCompetencyCode());
        }
    }

    private String determineAlertType(String title) {
        if (title.contains("Critical")) return "RISK_LEVEL";
        if (title.contains("Mitigation")) return "NO_MITIGATION";
        if (title.contains("Successor")) return "SUCCESSION_GAP";
        if (title.contains("Concentration")) return "CONCENTRATION";
        return "OTHER";
    }

    private LocalDate calculateAlertDueDate(AlertPriority priority) {
        return switch (priority) {
            case URGENT -> LocalDate.now().plusDays(1);
            case HIGH -> LocalDate.now().plusDays(7);
            case MEDIUM -> LocalDate.now().plusDays(14);
            case LOW -> LocalDate.now().plusDays(30);
        };
    }

    public RiskAlertDTO acknowledgeAlert(UUID alertId, UUID acknowledgedBy) {
        RiskAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found: " + alertId));

        if (alert.getStatus() != AlertStatus.ACTIVE) {
            throw new IllegalStateException("Can only acknowledge ACTIVE alerts");
        }

        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        alert.setAcknowledgedAt(LocalDateTime.now());
        alert.setAcknowledgedBy(acknowledgedBy);

        alert = alertRepository.save(alert);
        return toAlertDTO(alert);
    }

    public RiskAlertDTO assignAlert(UUID alertId, UUID assignedTo) {
        RiskAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found: " + alertId));

        alert.setAssignedTo(assignedTo);
        alert.setAssignedAt(LocalDateTime.now());
        if (alert.getStatus() == AlertStatus.ACKNOWLEDGED) {
            alert.setStatus(AlertStatus.IN_PROGRESS);
        }

        alert = alertRepository.save(alert);
        return toAlertDTO(alert);
    }

    public RiskAlertDTO resolveAlert(UUID alertId, String resolution) {
        RiskAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found: " + alertId));

        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(LocalDateTime.now());
        alert.setResolutionNotes(resolution);

        alert = alertRepository.save(alert);
        return toAlertDTO(alert);
    }

    public RiskAlertDTO escalateAlert(UUID alertId, UUID escalateTo, String reason) {
        RiskAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found: " + alertId));

        alert.setStatus(AlertStatus.ESCALATED);
        alert.setEscalationLevel(alert.getEscalationLevel() + 1);
        alert.setEscalatedTo(escalateTo);
        alert.setEscalationReason(reason);

        alert = alertRepository.save(alert);
        log.info("Escalated alert {} to level {}", alertId, alert.getEscalationLevel());
        
        return toAlertDTO(alert);
    }

    @Transactional(readOnly = true)
    public List<RiskAlertDTO> getActiveAlerts(UUID matrixId) {
        List<RiskAlert> alerts = matrixId != null ?
                alertRepository.findActiveAlertsByMatrix(matrixId) :
                alertRepository.findActiveAlerts();
        return alerts.stream().map(this::toAlertDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RiskAlertDTO> getUrgentAlerts() {
        return alertRepository.findUrgentAlerts().stream()
                .map(this::toAlertDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RiskAlertDTO> getAlertsByAssignee(UUID userId) {
        return alertRepository.findAlertsByAssignee(userId).stream()
                .map(this::toAlertDTO)
                .collect(Collectors.toList());
    }

    // ==================== MITIGATION PLAN MANAGEMENT ====================

    public MitigationPlanDTO createMitigationPlan(CreateMitigationPlanRequest request) {
        CompetencyRisk risk = competencyRiskRepository.findById(request.getCompetencyRiskId())
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + request.getCompetencyRiskId()));

        if (planRepository.existsByPlanCode(request.getPlanCode())) {
            throw new IllegalArgumentException("Plan code already exists: " + request.getPlanCode());
        }

        MitigationPlan plan = MitigationPlan.builder()
                .planCode(request.getPlanCode())
                .competencyRisk(risk)
                .title(request.getTitle())
                .description(request.getDescription())
                .objective(request.getObjective())
                .status(MitigationStatus.PLANNED)
                .targetRiskReduction(request.getTargetRiskReduction())
                .startDate(request.getStartDate())
                .targetEndDate(request.getTargetEndDate())
                .progressPercentage(0)
                .ownerId(request.getOwnerId())
                .budget(request.getBudget())
                .currency(request.getCurrency() != null ? request.getCurrency() : "EUR")
                .linkedPdiIds(request.getLinkedPdiIds())
                .metadata(request.getMetadata())
                .build();

        plan = planRepository.save(plan);
        log.info("Created mitigation plan: {} for risk {}", plan.getPlanCode(), risk.getCompetencyCode());
        
        return toPlanDTO(plan);
    }

    public MitigationPlanDTO updateMitigationPlan(UUID planId, UpdateMitigationPlanRequest request) {
        MitigationPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + planId));

        if (request.getTitle() != null) plan.setTitle(request.getTitle());
        if (request.getDescription() != null) plan.setDescription(request.getDescription());
        if (request.getObjective() != null) plan.setObjective(request.getObjective());
        if (request.getTargetRiskReduction() != null) plan.setTargetRiskReduction(request.getTargetRiskReduction());
        if (request.getStartDate() != null) plan.setStartDate(request.getStartDate());
        if (request.getTargetEndDate() != null) plan.setTargetEndDate(request.getTargetEndDate());
        if (request.getProgressPercentage() != null) plan.setProgressPercentage(request.getProgressPercentage());
        if (request.getBudget() != null) plan.setBudget(request.getBudget());
        if (request.getActualCost() != null) plan.setActualCost(request.getActualCost());
        if (request.getLinkedPdiIds() != null) plan.setLinkedPdiIds(request.getLinkedPdiIds());

        plan = planRepository.save(plan);
        return toPlanDTO(plan);
    }

    public MitigationPlanDTO startMitigationPlan(UUID planId) {
        MitigationPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + planId));

        if (plan.getStatus() != MitigationStatus.PLANNED) {
            throw new IllegalStateException("Can only start PLANNED plans");
        }

        plan.setStatus(MitigationStatus.IN_PROGRESS);
        if (plan.getStartDate() == null) {
            plan.setStartDate(LocalDate.now());
        }

        plan = planRepository.save(plan);
        return toPlanDTO(plan);
    }

    public MitigationPlanDTO completeMitigationPlan(UUID planId, Integer actualRiskReduction) {
        MitigationPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + planId));

        plan.setStatus(MitigationStatus.COMPLETED);
        plan.setActualEndDate(LocalDate.now());
        plan.setProgressPercentage(100);
        plan.setActualRiskReduction(actualRiskReduction);

        // Update the competency risk scores based on reduction
        CompetencyRisk risk = plan.getCompetencyRisk();
        if (actualRiskReduction != null && actualRiskReduction > 0) {
            BigDecimal newScore = risk.getOverallRiskScore()
                    .subtract(new BigDecimal(actualRiskReduction));
            if (newScore.compareTo(BigDecimal.ZERO) < 0) {
                newScore = BigDecimal.ZERO;
            }
            risk.setOverallRiskScore(newScore);
            
            // Recalculate risk level
            RamMatrix matrix = risk.getRamMatrix();
            int scoreInt = newScore.intValue();
            if (scoreInt >= matrix.getCriticalThreshold()) {
                risk.setRiskLevel(RiskLevel.CRITICAL);
            } else if (scoreInt >= matrix.getHighThreshold()) {
                risk.setRiskLevel(RiskLevel.HIGH);
            } else if (scoreInt >= matrix.getMediumThreshold()) {
                risk.setRiskLevel(RiskLevel.MEDIUM);
            } else {
                risk.setRiskLevel(RiskLevel.LOW);
            }
            
            competencyRiskRepository.save(risk);
            createHistorySnapshot(risk, "Risk reduced after mitigation plan completion: " + plan.getPlanCode());
        }

        plan = planRepository.save(plan);
        log.info("Completed mitigation plan: {} with {} points risk reduction", 
                plan.getPlanCode(), actualRiskReduction);
        
        return toPlanDTO(plan);
    }

    @Transactional(readOnly = true)
    public List<MitigationPlanDTO> getMitigationPlans(UUID riskId) {
        return planRepository.findByCompetencyRiskId(riskId).stream()
                .map(this::toPlanDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MitigationPlanDTO> getActivePlans() {
        return planRepository.findActivePlans().stream()
                .map(this::toPlanDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MitigationPlanDTO> getOverduePlans() {
        return planRepository.findOverduePlans(LocalDate.now()).stream()
                .map(this::toPlanDTO)
                .collect(Collectors.toList());
    }

    // ==================== MITIGATION ACTIONS ====================

    public MitigationActionDTO addAction(UUID planId, CreateMitigationActionRequest request) {
        MitigationPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + planId));

        int nextOrder = plan.getActions().size() + 1;

        MitigationAction action = MitigationAction.builder()
                .mitigationPlan(plan)
                .actionOrder(request.getActionOrder() != null ? request.getActionOrder() : nextOrder)
                .title(request.getTitle())
                .description(request.getDescription())
                .actionType(request.getActionType() != null ? MitigationActionType.valueOf(request.getActionType()) : null)
                .status(MitigationStatus.PLANNED)
                .assignedTo(request.getAssignedTo())
                .startDate(request.getStartDate())
                .dueDate(request.getDueDate())
                .progressPercentage(0)
                .targetEmployees(request.getTargetEmployees())
                .metadata(request.getMetadata())
                .build();

        action = actionRepository.save(action);
        return toActionDTO(action);
    }

    public MitigationActionDTO updateAction(UUID actionId, UpdateMitigationActionRequest request) {
        MitigationAction action = actionRepository.findById(actionId)
                .orElseThrow(() -> new IllegalArgumentException("Action not found: " + actionId));

        if (request.getTitle() != null) action.setTitle(request.getTitle());
        if (request.getDescription() != null) action.setDescription(request.getDescription());
        if (request.getStatus() != null) action.setStatus(request.getStatus());
        if (request.getAssignedTo() != null) action.setAssignedTo(request.getAssignedTo());
        if (request.getDueDate() != null) action.setDueDate(request.getDueDate());
        if (request.getProgressPercentage() != null) action.setProgressPercentage(request.getProgressPercentage());
        if (request.getNotes() != null) action.setNotes(request.getNotes());
        if (request.getOutcome() != null) action.setOutcome(request.getOutcome());

        if (request.getStatus() == MitigationStatus.COMPLETED && action.getCompletedDate() == null) {
            action.setCompletedDate(LocalDate.now());
            action.setProgressPercentage(100);
        }

        action = actionRepository.save(action);

        // Update plan progress
        updatePlanProgress(action.getMitigationPlan().getId());

        return toActionDTO(action);
    }

    private void updatePlanProgress(UUID planId) {
        Long total = actionRepository.countByPlan(planId);
        Long completed = actionRepository.countCompletedByPlan(planId);
        
        if (total > 0) {
            int progress = (int) ((completed * 100) / total);
            MitigationPlan plan = planRepository.findById(planId).orElseThrow();
            plan.setProgressPercentage(progress);
            planRepository.save(plan);
        }
    }

    @Transactional(readOnly = true)
    public List<MitigationActionDTO> getActions(UUID planId) {
        return actionRepository.findByMitigationPlanIdOrderByActionOrder(planId).stream()
                .map(this::toActionDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MitigationActionDTO> getMyActions(UUID userId) {
        return actionRepository.findByAssignee(userId).stream()
                .map(this::toActionDTO)
                .collect(Collectors.toList());
    }

    // ==================== KEY PERSON RISK LINKS ====================

    public KeyPersonRiskLinkDTO linkKeyPerson(UUID riskId, CreateKeyPersonLinkRequest request) {
        CompetencyRisk risk = competencyRiskRepository.findById(riskId)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));

        // Check if already linked
        if (keyPersonLinkRepository.findByCompetencyRiskIdAndKeyPersonId(riskId, request.getKeyPersonId()).isPresent()) {
            throw new IllegalArgumentException("Key person already linked to this risk");
        }

        KeyPersonRiskLink link = KeyPersonRiskLink.builder()
                .competencyRisk(risk)
                .keyPersonId(request.getKeyPersonId())
                .employeeId(request.getEmployeeId())
                .employeeName(request.getEmployeeName())
                .keyPersonScore(request.getKeyPersonScore())
                .criticalityScore(request.getCriticalityScore())
                .rarityScore(request.getRarityScore())
                .impactScore(request.getImpactScore())
                .riskScore(request.getRiskScore())
                .competencyLevel(request.getCompetencyLevel())
                .departureRisk(request.getDepartureRisk())
                .successionStatus(request.getSuccessionStatus())
                .hasSuccessor(request.getHasSuccessor() != null ? request.getHasSuccessor() : false)
                .successorIds(request.getSuccessorIds())
                .notes(request.getNotes())
                .build();

        link = keyPersonLinkRepository.save(link);

        // Update key persons count
        risk.setKeyPersonsCount(keyPersonLinkRepository.findByCompetencyRiskId(riskId).size());
        competencyRiskRepository.save(risk);

        return toKeyPersonLinkDTO(link);
    }

    @Transactional(readOnly = true)
    public List<KeyPersonRiskLinkDTO> getKeyPersonLinks(UUID riskId) {
        return keyPersonLinkRepository.findByCompetencyRiskId(riskId).stream()
                .map(this::toKeyPersonLinkDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<KeyPersonRiskLinkDTO> getKeyPersonsWithoutSuccessors() {
        return keyPersonLinkRepository.findKeyPersonsWithoutSuccessors().stream()
                .map(this::toKeyPersonLinkDTO)
                .collect(Collectors.toList());
    }

    // ==================== RISK SCENARIOS ====================

    public RiskScenarioDTO createScenario(CreateRiskScenarioRequest request) {
        RamMatrix matrix = matrixRepository.findById(request.getRamMatrixId())
                .orElseThrow(() -> new IllegalArgumentException("Matrix not found: " + request.getRamMatrixId()));

        if (scenarioRepository.existsByScenarioCode(request.getScenarioCode())) {
            throw new IllegalArgumentException("Scenario code already exists");
        }

        RiskScenario scenario = RiskScenario.builder()
                .scenarioCode(request.getScenarioCode())
                .ramMatrix(matrix)
                .name(request.getName())
                .description(request.getDescription())
                .scenarioType(request.getScenarioType())
                .parameters(request.getParameters())
                .probabilityPercentage(request.getProbabilityPercentage())
                .isBaseline(request.getIsBaseline() != null ? request.getIsBaseline() : false)
                .notes(request.getNotes())
                .build();

        scenario = scenarioRepository.save(scenario);
        return toScenarioDTO(scenario);
    }

    public RiskScenarioDTO simulateScenario(UUID scenarioId, UUID simulatedBy) {
        RiskScenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new IllegalArgumentException("Scenario not found: " + scenarioId));

        // Simulate based on scenario type
        Map<String, Object> impactAnalysis = new HashMap<>();
        List<UUID> affectedCompetencies = new ArrayList<>();
        BigDecimal overallImpact = BigDecimal.ZERO;

        List<CompetencyRisk> risks = competencyRiskRepository.findByRamMatrixId(scenario.getRamMatrix().getId());
        
        switch (scenario.getScenarioType()) {
            case "DEPARTURE" -> {
                // Simulate key person departure impact
                List<UUID> departingPersons = (List<UUID>) scenario.getParameters().get("departingPersonIds");
                if (departingPersons != null) {
                    for (CompetencyRisk risk : risks) {
                        if (risk.getKeyPersonIds() != null && 
                            risk.getKeyPersonIds().stream().anyMatch(departingPersons::contains)) {
                            affectedCompetencies.add(risk.getCompetencyId());
                            // Increase risk score by departure impact factor
                            BigDecimal impactFactor = new BigDecimal("1.3");
                            BigDecimal projectedScore = risk.getOverallRiskScore().multiply(impactFactor);
                            impactAnalysis.put(risk.getCompetencyCode(), Map.of(
                                "currentScore", risk.getOverallRiskScore(),
                                "projectedScore", projectedScore.min(new BigDecimal("100")),
                                "impact", "HIGH"
                            ));
                            overallImpact = overallImpact.add(projectedScore.subtract(risk.getOverallRiskScore()));
                        }
                    }
                }
            }
            case "GROWTH" -> {
                // Simulate growth impact on competency needs
                Integer growthPercentage = (Integer) scenario.getParameters().get("growthPercentage");
                if (growthPercentage != null) {
                    for (CompetencyRisk risk : risks) {
                        if (risk.getRiskLevel() == RiskLevel.HIGH || risk.getRiskLevel() == RiskLevel.CRITICAL) {
                            affectedCompetencies.add(risk.getCompetencyId());
                            BigDecimal growthFactor = new BigDecimal(1 + growthPercentage / 100.0);
                            BigDecimal projectedScore = risk.getOverallRiskScore().multiply(growthFactor);
                            impactAnalysis.put(risk.getCompetencyCode(), Map.of(
                                "currentScore", risk.getOverallRiskScore(),
                                "projectedScore", projectedScore.min(new BigDecimal("100")),
                                "additionalHeadcount", Math.round(risk.getHoldersCount() * growthPercentage / 100.0)
                            ));
                            overallImpact = overallImpact.add(projectedScore.subtract(risk.getOverallRiskScore()));
                        }
                    }
                }
            }
            case "MARKET_CHANGE" -> {
                // Simulate market change impact
                for (CompetencyRisk risk : risks) {
                    if (risk.getHhiIndex() != null && risk.getHhiIndex().compareTo(new BigDecimal("0.2")) > 0) {
                        affectedCompetencies.add(risk.getCompetencyId());
                        impactAnalysis.put(risk.getCompetencyCode(), Map.of(
                            "currentHHI", risk.getHhiIndex(),
                            "marketRisk", "ELEVATED",
                            "recommendation", "Diversify competency holders"
                        ));
                        overallImpact = overallImpact.add(new BigDecimal("10"));
                    }
                }
            }
        }

        scenario.setImpactAnalysis(impactAnalysis);
        scenario.setAffectedCompetencies(affectedCompetencies);
        scenario.setOverallImpactScore(overallImpact.divide(new BigDecimal(Math.max(1, affectedCompetencies.size())), 
                2, RoundingMode.HALF_UP));
        scenario.setSimulatedAt(LocalDateTime.now());
        scenario.setSimulatedBy(simulatedBy);

        scenario = scenarioRepository.save(scenario);
        log.info("Simulated scenario: {} affecting {} competencies", 
                scenario.getScenarioCode(), affectedCompetencies.size());
        
        return toScenarioDTO(scenario);
    }

    @Transactional(readOnly = true)
    public List<RiskScenarioDTO> getScenarios(UUID matrixId) {
        return scenarioRepository.findByRamMatrixId(matrixId).stream()
                .map(this::toScenarioDTO)
                .collect(Collectors.toList());
    }

    // ==================== DASHBOARDS & ANALYTICS ====================

    @Transactional(readOnly = true)
    public RamDashboardDTO getDashboard(UUID matrixId) {
        RamMatrix matrix = matrixRepository.findById(matrixId)
                .orElseThrow(() -> new IllegalArgumentException("Matrix not found: " + matrixId));

        List<CompetencyRisk> risks = competencyRiskRepository.findByRamMatrixId(matrixId);
        
        // Risk level distribution
        Map<String, Long> riskDistribution = risks.stream()
                .collect(Collectors.groupingBy(r -> r.getRiskLevel().name(), Collectors.counting()));

        // Average risk score
        BigDecimal avgRisk = competencyRiskRepository.calculateAverageRiskScore(matrixId);

        // Alert counts
        Long activeAlerts = alertRepository.countByMatrixAndStatus(matrixId, AlertStatus.ACTIVE);
        Long acknowledgedAlerts = alertRepository.countByMatrixAndStatus(matrixId, AlertStatus.ACKNOWLEDGED);
        
        // Mitigation progress
        BigDecimal avgMitigationProgress = planRepository.calculateAverageProgress(matrixId);
        Long activePlans = planRepository.countByMatrixAndStatus(matrixId, MitigationStatus.IN_PROGRESS);
        Long completedPlans = planRepository.countByMatrixAndStatus(matrixId, MitigationStatus.COMPLETED);

        // Key persons
        Long keyPersonsCount = keyPersonLinkRepository.countDistinctKeyPersonsByMatrix(matrixId);

        // Top risks
        List<CompetencyRiskDTO> topRisks = competencyRiskRepository.findTopRisks(matrixId, PageRequest.of(0, 5))
                .stream().map(this::toCompetencyRiskDTO).collect(Collectors.toList());

        // Recent alerts
        List<RiskAlertDTO> recentAlerts = alertRepository.findRecentAlerts(matrixId, 
                LocalDateTime.now().minusDays(7)).stream()
                .map(this::toAlertDTO)
                .limit(5)
                .collect(Collectors.toList());

        return RamDashboardDTO.builder()
                .matrixId(matrixId)
                .matrixName(matrix.getName())
                .matrixStatus(matrix.getStatus().name())
                .totalRisks(risks.size())
                .criticalRisks(riskDistribution.getOrDefault("CRITICAL", 0L).intValue())
                .highRisks(riskDistribution.getOrDefault("HIGH", 0L).intValue())
                .mediumRisks(riskDistribution.getOrDefault("MEDIUM", 0L).intValue())
                .lowRisks(riskDistribution.getOrDefault("LOW", 0L).intValue())
                .averageRiskScore(avgRisk != null ? avgRisk : BigDecimal.ZERO)
                .activeAlerts(activeAlerts.intValue())
                .acknowledgedAlerts(acknowledgedAlerts.intValue())
                .activeMitigationPlans(activePlans.intValue())
                .completedMitigationPlans(completedPlans.intValue())
                .averageMitigationProgress(avgMitigationProgress != null ? avgMitigationProgress : BigDecimal.ZERO)
                .keyPersonsLinked(keyPersonsCount.intValue())
                .topRisks(topRisks)
                .recentAlerts(recentAlerts)
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    @Transactional(readOnly = true)
    public RiskTrendAnalysisDTO analyzeTrends(UUID matrixId, LocalDate startDate, LocalDate endDate) {
        List<LocalDate> snapshotDates = historyRepository.findSnapshotDatesForMatrix(matrixId, 
                PageRequest.of(0, 50));
        
        // Filter by date range
        List<LocalDate> relevantDates = snapshotDates.stream()
                .filter(d -> !d.isBefore(startDate) && !d.isAfter(endDate))
                .collect(Collectors.toList());

        List<Map<String, Object>> trendData = new ArrayList<>();
        
        for (LocalDate date : relevantDates) {
            List<RiskHistory> historyAtDate = historyRepository.findMatrixHistoryAtDate(matrixId, date);
            
            BigDecimal avgScore = historyAtDate.stream()
                    .filter(h -> h.getOverallRiskScore() != null)
                    .map(RiskHistory::getOverallRiskScore)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(Math.max(1, historyAtDate.size())), 2, RoundingMode.HALF_UP);

            long criticalCount = historyAtDate.stream()
                    .filter(h -> h.getRiskLevel() == RiskLevel.CRITICAL)
                    .count();

            trendData.add(Map.of(
                "date", date,
                "averageRiskScore", avgScore,
                "criticalRisksCount", criticalCount,
                "totalRisks", historyAtDate.size()
            ));
        }

        // Calculate overall trend
        String overallTrend = "STABLE";
        if (trendData.size() >= 2) {
            BigDecimal firstScore = (BigDecimal) trendData.get(0).get("averageRiskScore");
            BigDecimal lastScore = (BigDecimal) trendData.get(trendData.size() - 1).get("averageRiskScore");
            
            if (lastScore.compareTo(firstScore.multiply(new BigDecimal("1.1"))) > 0) {
                overallTrend = "DETERIORATING";
            } else if (lastScore.compareTo(firstScore.multiply(new BigDecimal("0.9"))) < 0) {
                overallTrend = "IMPROVING";
            }
        }

        return RiskTrendAnalysisDTO.builder()
                .matrixId(matrixId)
                .startDate(startDate)
                .endDate(endDate)
                .trendData(trendData)
                .overallTrend(overallTrend)
                .dataPoints(trendData.size())
                .build();
    }

    // ==================== DTO CONVERTERS ====================

    private RamMatrixDTO toMatrixDTO(RamMatrix matrix) {
        return RamMatrixDTO.builder()
                .id(matrix.getId())
                .matrixCode(matrix.getMatrixCode())
                .name(matrix.getName())
                .description(matrix.getDescription())
                .organizationId(matrix.getOrganizationId())
                .departmentId(matrix.getDepartmentId())
                .status(matrix.getStatus().name())
                .criticalityWeight(matrix.getCriticalityWeight())
                .rarityWeight(matrix.getRarityWeight())
                .impactWeight(matrix.getImpactWeight())
                .replacementWeight(matrix.getReplacementWeight())
                .trendWeight(matrix.getTrendWeight())
                .criticalThreshold(matrix.getCriticalThreshold())
                .highThreshold(matrix.getHighThreshold())
                .mediumThreshold(matrix.getMediumThreshold())
                .effectiveDate(matrix.getEffectiveDate())
                .reviewDate(matrix.getReviewDate())
                .ownerId(matrix.getOwnerId())
                .isActive(matrix.getIsActive())
                .risksCount(matrix.getCompetencyRisks() != null ? matrix.getCompetencyRisks().size() : 0)
                .alertsCount(matrix.getAlerts() != null ? 
                        (int) matrix.getAlerts().stream()
                                .filter(a -> a.getStatus() == AlertStatus.ACTIVE)
                                .count() : 0)
                .createdAt(matrix.getCreatedAt())
                .updatedAt(matrix.getUpdatedAt())
                .build();
    }

    private CompetencyRiskDTO toCompetencyRiskDTO(CompetencyRisk risk) {
        return CompetencyRiskDTO.builder()
                .id(risk.getId())
                .matrixId(risk.getRamMatrix().getId())
                .competencyId(risk.getCompetencyId())
                .competencyCode(risk.getCompetencyCode())
                .competencyName(risk.getCompetencyName())
                .criticalityScore(risk.getCriticalityScore())
                .rarityScore(risk.getRarityScore())
                .impactScore(risk.getImpactScore())
                .replacementScore(risk.getReplacementScore())
                .trendScore(risk.getTrendScore())
                .overallRiskScore(risk.getOverallRiskScore())
                .riskLevel(risk.getRiskLevel() != null ? risk.getRiskLevel().name() : null)
                .trendDirection(risk.getTrendDirection() != null ? risk.getTrendDirection().name() : null)
                .hhiIndex(risk.getHhiIndex())
                .keyPersonsCount(risk.getKeyPersonsCount())
                .holdersCount(risk.getHoldersCount())
                .criticalityJustification(risk.getCriticalityJustification())
                .impactJustification(risk.getImpactJustification())
                .replacementJustification(risk.getReplacementJustification())
                .notes(risk.getNotes())
                .lastAssessedAt(risk.getLastAssessedAt())
                .nextReviewDate(risk.getNextReviewDate())
                .isCriticalCompetency(risk.getIsCriticalCompetency())
                .activeMitigationPlans(risk.getMitigationPlans() != null ?
                        (int) risk.getMitigationPlans().stream()
                                .filter(p -> p.getStatus() == MitigationStatus.IN_PROGRESS)
                                .count() : 0)
                .build();
    }

    private RiskHistoryDTO toHistoryDTO(RiskHistory history) {
        return RiskHistoryDTO.builder()
                .id(history.getId())
                .riskId(history.getCompetencyRisk().getId())
                .snapshotDate(history.getSnapshotDate())
                .criticalityScore(history.getCriticalityScore())
                .rarityScore(history.getRarityScore())
                .impactScore(history.getImpactScore())
                .replacementScore(history.getReplacementScore())
                .trendScore(history.getTrendScore())
                .overallRiskScore(history.getOverallRiskScore())
                .riskLevel(history.getRiskLevel() != null ? history.getRiskLevel().name() : null)
                .keyPersonsCount(history.getKeyPersonsCount())
                .holdersCount(history.getHoldersCount())
                .hhiIndex(history.getHhiIndex())
                .changeReason(history.getChangeReason())
                .build();
    }

    private RiskAlertDTO toAlertDTO(RiskAlert alert) {
        return RiskAlertDTO.builder()
                .id(alert.getId())
                .alertCode(alert.getAlertCode())
                .matrixId(alert.getRamMatrix().getId())
                .riskId(alert.getCompetencyRisk() != null ? alert.getCompetencyRisk().getId() : null)
                .competencyCode(alert.getCompetencyRisk() != null ? 
                        alert.getCompetencyRisk().getCompetencyCode() : null)
                .alertType(alert.getAlertType())
                .title(alert.getTitle())
                .description(alert.getDescription())
                .priority(alert.getPriority().name())
                .status(alert.getStatus().name())
                .triggeredAt(alert.getTriggeredAt())
                .acknowledgedAt(alert.getAcknowledgedAt())
                .resolvedAt(alert.getResolvedAt())
                .riskScoreAtTrigger(alert.getRiskScoreAtTrigger())
                .escalationLevel(alert.getEscalationLevel())
                .assignedTo(alert.getAssignedTo())
                .dueDate(alert.getDueDate())
                .resolutionNotes(alert.getResolutionNotes())
                .build();
    }

    private MitigationPlanDTO toPlanDTO(MitigationPlan plan) {
        return MitigationPlanDTO.builder()
                .id(plan.getId())
                .planCode(plan.getPlanCode())
                .riskId(plan.getCompetencyRisk().getId())
                .competencyCode(plan.getCompetencyRisk().getCompetencyCode())
                .title(plan.getTitle())
                .description(plan.getDescription())
                .objective(plan.getObjective())
                .status(plan.getStatus().name())
                .targetRiskReduction(plan.getTargetRiskReduction())
                .actualRiskReduction(plan.getActualRiskReduction())
                .startDate(plan.getStartDate())
                .targetEndDate(plan.getTargetEndDate())
                .actualEndDate(plan.getActualEndDate())
                .progressPercentage(plan.getProgressPercentage())
                .ownerId(plan.getOwnerId())
                .budget(plan.getBudget())
                .currency(plan.getCurrency())
                .actualCost(plan.getActualCost())
                .actionsCount(plan.getActions() != null ? plan.getActions().size() : 0)
                .completedActionsCount(plan.getActions() != null ?
                        (int) plan.getActions().stream()
                                .filter(a -> a.getStatus() == MitigationStatus.COMPLETED)
                                .count() : 0)
                .createdAt(plan.getCreatedAt())
                .build();
    }

    private MitigationActionDTO toActionDTO(MitigationAction action) {
        return MitigationActionDTO.builder()
                .id(action.getId())
                .planId(action.getMitigationPlan().getId())
                .actionOrder(action.getActionOrder())
                .title(action.getTitle())
                .description(action.getDescription())
                .actionType(action.getActionType().name())
                .status(action.getStatus().name())
                .assignedTo(action.getAssignedTo())
                .startDate(action.getStartDate())
                .dueDate(action.getDueDate())
                .completedDate(action.getCompletedDate())
                .progressPercentage(action.getProgressPercentage())
                .notes(action.getNotes())
                .outcome(action.getOutcome())
                .targetEmployeesCount(action.getTargetEmployees() != null ? 
                        action.getTargetEmployees().size() : 0)
                .build();
    }

    private KeyPersonRiskLinkDTO toKeyPersonLinkDTO(KeyPersonRiskLink link) {
        return KeyPersonRiskLinkDTO.builder()
                .id(link.getId())
                .riskId(link.getCompetencyRisk().getId())
                .competencyCode(link.getCompetencyRisk().getCompetencyCode())
                .keyPersonId(link.getKeyPersonId())
                .employeeId(link.getEmployeeId())
                .employeeName(link.getEmployeeName())
                .keyPersonScore(link.getKeyPersonScore())
                .criticalityScore(link.getCriticalityScore())
                .rarityScore(link.getRarityScore())
                .impactScore(link.getImpactScore())
                .riskScore(link.getRiskScore())
                .competencyLevel(link.getCompetencyLevel())
                .departureRisk(link.getDepartureRisk())
                .successionStatus(link.getSuccessionStatus())
                .hasSuccessor(link.getHasSuccessor())
                .successorsCount(link.getSuccessorIds() != null ? link.getSuccessorIds().size() : 0)
                .notes(link.getNotes())
                .build();
    }

    private RiskScenarioDTO toScenarioDTO(RiskScenario scenario) {
        return RiskScenarioDTO.builder()
                .id(scenario.getId())
                .scenarioCode(scenario.getScenarioCode())
                .matrixId(scenario.getRamMatrix().getId())
                .name(scenario.getName())
                .description(scenario.getDescription())
                .scenarioType(scenario.getScenarioType())
                .parameters(scenario.getParameters())
                .impactAnalysis(scenario.getImpactAnalysis())
                .affectedCompetenciesCount(scenario.getAffectedCompetencies() != null ? 
                        scenario.getAffectedCompetencies().size() : 0)
                .overallImpactScore(scenario.getOverallImpactScore())
                .probabilityPercentage(scenario.getProbabilityPercentage())
                .simulatedAt(scenario.getSimulatedAt())
                .isBaseline(scenario.getIsBaseline())
                .notes(scenario.getNotes())
                .build();
    }
}
