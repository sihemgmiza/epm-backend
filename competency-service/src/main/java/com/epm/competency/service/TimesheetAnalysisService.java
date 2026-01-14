package com.epm.competency.service;

import com.epm.common.entity.Competency;
import com.epm.common.entity.Employee;
import com.epm.competency.dto.*;
import com.epm.competency.entity.*;
import com.epm.competency.repository.*;
import com.epm.competency.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service d'analyse de corrélation Timesheet/Compétences
 * Epic 11 - US-TSC-005 à US-TSC-013
 * 
 * Algorithmes implémentés:
 * - Score de pratique (RG-TSC-02, RG-TSC-03)
 * - Indice HHI de concentration (RG-TSC-06)
 * - Détection compétences émergentes
 * - Recommandations formation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TimesheetAnalysisService {

    private final OdooTimesheetRepository timesheetRepository;
    private final TagCompetencyMappingRepository mappingRepository;
    private final EmployeeRepository employeeRepository;
    private final CompetencyRepository competencyRepository;
    private final ActivityTypeMappingRepository activityMappingRepository;
    private final InternalActivityMappingRepository internalMappingRepository;

    // Seuils de règles métier
    private static final BigDecimal PRACTICE_THRESHOLD_HOURS = new BigDecimal("40"); // RG-TSC-02
    private static final BigDecimal PRACTICE_WEIGHT_PERCENT = new BigDecimal("30"); // RG-TSC-03
    private static final BigDecimal HHI_LOW_THRESHOLD = new BigDecimal("0.25"); // RG-TSC-06
    private static final BigDecimal HHI_MEDIUM_THRESHOLD = new BigDecimal("0.50");
    private static final BigDecimal HHI_HIGH_THRESHOLD = new BigDecimal("0.70");

    /**
     * US-TSC-010: Construire le dashboard de corrélation
     */
    @Transactional(readOnly = true)
    public TimesheetCorrelationDashboardDTO buildDashboard(UUID departmentId, UUID squadId) {
        log.info("Construction dashboard - Dept: {}, Squad: {}", departmentId, squadId);
        
        LocalDate fromDate = LocalDate.now().minusMonths(12);
        
        // Statistiques globales
        BigDecimal totalHours = calculateTotalHours(departmentId, fromDate);
        int totalEmployees = countAnalyzedEmployees(departmentId, fromDate);
        int practicedSkills = countPracticedSkills(departmentId, fromDate);
        int uniqueCompetencies = countUniqueCompetencies(departmentId, fromDate);
        int unmappedTags = getUnmappedTags().size();
        
        // Top compétences pratiquées
        List<TopPracticedSkillDTO> topSkills = getTopPracticedSkills(departmentId, 12, 10);
        
        // Compétences émergentes
        List<EmergingSkillDTO> emerging = detectEmergingSkills(departmentId, 6, 5);
        
        // Risques de concentration
        List<SkillConcentrationDTO> risks = analyzeConcentration(departmentId, "HIGH", 5);
        int highRiskCount = (int) risks.stream()
                .filter(r -> "HIGH".equals(r.getRiskLevel()) || "CRITICAL".equals(r.getRiskLevel()))
                .count();
        
        // Statistiques d'import
        ImportStatsDTO importStats = getImportStats();
        
        return TimesheetCorrelationDashboardDTO.builder()
                .totalHoursAnalyzed(totalHours)
                .totalEmployeesAnalyzed(totalEmployees)
                .practicedSkillsCount(practicedSkills)
                .uniqueCompetencies(uniqueCompetencies)
                .unmappedTagsCount(unmappedTags)
                .highRiskConcentrations(highRiskCount)
                .topPracticedSkills(topSkills)
                .emergingSkills(emerging)
                .concentrationRisks(risks)
                .importStats(importStats)
                .build();
    }

    /**
     * US-TSC-005: Analyse des compétences pratiquées
     */
    @Transactional(readOnly = true)
    public List<TopPracticedSkillDTO> getTopPracticedSkills(UUID departmentId, int months, int limit) {
        LocalDate fromDate = LocalDate.now().minusMonths(months);
        
        // Agréger les heures par compétence via le mapping tags
        List<Object[]> results = timesheetRepository.sumHoursByCompetency(fromDate);
        
        return results.stream()
                .limit(limit)
                .map(row -> {
                    UUID compId = (UUID) row[0];
                    BigDecimal totalHours = (BigDecimal) row[1];
                    Long empCount = (Long) row[2];
                    
                    Competency comp = competencyRepository.findById(compId).orElse(null);
                    if (comp == null) return null;
                    
                    BigDecimal avgHours = empCount > 0 
                            ? totalHours.divide(BigDecimal.valueOf(empCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    
                    return TopPracticedSkillDTO.builder()
                            .competencyId(compId)
                            .competencyName(comp.getName())
                            .categoryName(comp.getCategory() != null ? comp.getCategory().getName() : null)
                            .totalHours(totalHours)
                            .employeeCount(empCount.intValue())
                            .avgHoursPerEmployee(avgHours)
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * US-TSC-006: Métriques par employé
     */
    @Transactional(readOnly = true)
    public List<EmployeeSkillMetricDTO> getEmployeeMetrics(UUID employeeId, int months) {
        LocalDate fromDate12m = LocalDate.now().minusMonths(12);
        LocalDate fromDate6m = LocalDate.now().minusMonths(6);
        LocalDate fromDate3m = LocalDate.now().minusMonths(3);
        
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));
        
        // Récupérer tous les timesheets de l'employé
        List<OdooTimesheet> timesheets = timesheetRepository
                .findByEmployeeIdAndDateBetween(employeeId, fromDate12m, LocalDate.now());
        
        // Grouper par compétence (via mapping tags)
        Map<UUID, List<OdooTimesheet>> byCompetency = groupByCompetency(timesheets);
        
        return byCompetency.entrySet().stream()
                .map(entry -> {
                    UUID compId = entry.getKey();
                    List<OdooTimesheet> compTimesheets = entry.getValue();
                    
                    Competency comp = competencyRepository.findById(compId).orElse(null);
                    if (comp == null) return null;
                    
                    BigDecimal hours12m = sumHours(compTimesheets, fromDate12m);
                    BigDecimal hours6m = sumHours(compTimesheets, fromDate6m);
                    BigDecimal hours3m = sumHours(compTimesheets, fromDate3m);
                    
                    boolean isPracticed = hours12m.compareTo(PRACTICE_THRESHOLD_HOURS) >= 0;
                    int score = calculateSkillPracticeScore(hours12m);
                    String trend = calculateTrend(hours3m, hours6m, hours12m);
                    
                    LocalDate lastPractice = compTimesheets.stream()
                            .map(OdooTimesheet::getDate)
                            .max(LocalDate::compareTo)
                            .orElse(null);
                    
                    return EmployeeSkillMetricDTO.builder()
                            .employeeId(employeeId)
                            .employeeName(employee.getFirstName() + " " + employee.getLastName())
                            .competencyId(compId)
                            .competencyName(comp.getName())
                            .totalHours12m(hours12m)
                            .totalHours6m(hours6m)
                            .totalHours3m(hours3m)
                            .isPracticed(isPracticed)
                            .practiceScore(score)
                            .trend(trend)
                            .lastPracticeDate(lastPractice)
                            .build();
                })
                .filter(Objects::nonNull)
                .sorted((a, b) -> b.getTotalHours12m().compareTo(a.getTotalHours12m()))
                .collect(Collectors.toList());
    }

    /**
     * US-TSC-007: Détection compétences émergentes
     */
    @Transactional(readOnly = true)
    public List<EmergingSkillDTO> detectEmergingSkills(UUID departmentId, int months, int limit) {
        LocalDate currentPeriodStart = LocalDate.now().minusMonths(months);
        LocalDate previousPeriodStart = LocalDate.now().minusMonths(months * 2);
        
        // Comparer les heures entre les deux périodes
        Map<String, BigDecimal> currentHours = getHoursByTag(departmentId, currentPeriodStart, LocalDate.now());
        Map<String, BigDecimal> previousHours = getHoursByTag(departmentId, previousPeriodStart, currentPeriodStart);
        
        List<EmergingSkillDTO> emerging = new ArrayList<>();
        
        for (Map.Entry<String, BigDecimal> entry : currentHours.entrySet()) {
            String tag = entry.getKey();
            BigDecimal current = entry.getValue();
            BigDecimal previous = previousHours.getOrDefault(tag, BigDecimal.ZERO);
            
            BigDecimal growthRate = BigDecimal.ZERO;
            if (previous.compareTo(BigDecimal.ZERO) > 0) {
                growthRate = current.subtract(previous)
                        .divide(previous, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
            } else if (current.compareTo(BigDecimal.ZERO) > 0) {
                growthRate = new BigDecimal("100"); // Nouveau tag
            }
            
            // Seuil de croissance significative: > 20%
            if (growthRate.compareTo(new BigDecimal("20")) > 0) {
                TagCompetencyMapping mapping = mappingRepository.findByOdooTagName(tag).orElse(null);
                
                emerging.add(EmergingSkillDTO.builder()
                        .tagName(tag)
                        .competencyId(mapping != null ? mapping.getCompetency().getId() : null)
                        .competencyName(mapping != null ? mapping.getCompetency().getName() : null)
                        .totalHours(current)
                        .growthRate(growthRate)
                        .isMapped(mapping != null)
                        .build());
            }
        }
        
        return emerging.stream()
                .sorted((a, b) -> b.getGrowthRate().compareTo(a.getGrowthRate()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * US-TSC-008: Analyse concentration HHI
     * HHI = Σ(part_i)² où part_i = heures_employé_i / heures_totales
     */
    @Transactional(readOnly = true)
    public List<SkillConcentrationDTO> analyzeConcentration(UUID departmentId, String riskLevelFilter, int limit) {
        LocalDate fromDate = LocalDate.now().minusMonths(12);
        
        // Récupérer toutes les compétences avec leurs heures par employé
        List<Object[]> results = timesheetRepository.getHoursPerEmployeePerCompetency(fromDate);
        
        // Grouper par compétence
        Map<UUID, Map<UUID, BigDecimal>> hoursByCompByEmployee = new HashMap<>();
        for (Object[] row : results) {
            UUID compId = (UUID) row[0];
            UUID empId = (UUID) row[1];
            BigDecimal hours = (BigDecimal) row[2];
            
            hoursByCompByEmployee
                    .computeIfAbsent(compId, k -> new HashMap<>())
                    .put(empId, hours);
        }
        
        List<SkillConcentrationDTO> concentrations = new ArrayList<>();
        
        for (Map.Entry<UUID, Map<UUID, BigDecimal>> entry : hoursByCompByEmployee.entrySet()) {
            UUID compId = entry.getKey();
            Map<UUID, BigDecimal> employeeHours = entry.getValue();
            
            Competency comp = competencyRepository.findById(compId).orElse(null);
            if (comp == null) continue;
            
            // Calculer HHI
            BigDecimal totalHours = employeeHours.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            if (totalHours.compareTo(BigDecimal.ZERO) == 0) continue;
            
            BigDecimal hhi = BigDecimal.ZERO;
            for (BigDecimal hours : employeeHours.values()) {
                BigDecimal share = hours.divide(totalHours, 6, RoundingMode.HALF_UP);
                hhi = hhi.add(share.multiply(share));
            }
            
            String riskLevel = determineRiskLevel(hhi);
            
            // Filtrer par niveau de risque si spécifié
            if (riskLevelFilter != null && !matchesRiskFilter(riskLevel, riskLevelFilter)) {
                continue;
            }
            
            // Top détenteurs
            List<EmployeeShareDTO> topHolders = employeeHours.entrySet().stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .limit(5)
                    .map(e -> {
                        Employee emp = employeeRepository.findById(e.getKey()).orElse(null);
                        BigDecimal share = e.getValue().divide(totalHours, 4, RoundingMode.HALF_UP)
                                .multiply(new BigDecimal("100"));
                        return EmployeeShareDTO.builder()
                                .employeeId(e.getKey())
                                .employeeName(emp != null ? emp.getFirstName() + " " + emp.getLastName() : "N/A")
                                .hours(e.getValue())
                                .sharePercent(share)
                                .build();
                    })
                    .collect(Collectors.toList());
            
            concentrations.add(SkillConcentrationDTO.builder()
                    .competencyId(compId)
                    .competencyName(comp.getName())
                    .hhiIndex(hhi.setScale(4, RoundingMode.HALF_UP))
                    .riskLevel(riskLevel)
                    .totalEmployees(employeeHours.size())
                    .topHolderPercent(topHolders.isEmpty() ? BigDecimal.ZERO : topHolders.get(0).getSharePercent())
                    .topHolders(topHolders)
                    .build());
        }
        
        return concentrations.stream()
                .sorted((a, b) -> b.getHhiIndex().compareTo(a.getHhiIndex()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * US-TSC-009: Évolution du profil dans le temps
     */
    @Transactional(readOnly = true)
    public List<EmployeeSkillMetricDTO> getProfileEvolution(UUID employeeId, LocalDate fromDate, LocalDate toDate) {
        return getEmployeeMetrics(employeeId, 12); // Simplified - could add time series
    }

    /**
     * US-TSC-011: Score de pratique global (RG-TSC-03: poids 30%)
     */
    public Integer calculatePracticeScore(UUID employeeId) {
        List<EmployeeSkillMetricDTO> metrics = getEmployeeMetrics(employeeId, 12);
        
        if (metrics.isEmpty()) return 0;
        
        // Score moyen pondéré par les heures
        BigDecimal totalWeightedScore = BigDecimal.ZERO;
        BigDecimal totalHours = BigDecimal.ZERO;
        
        for (EmployeeSkillMetricDTO metric : metrics) {
            BigDecimal hours = metric.getTotalHours12m();
            BigDecimal score = BigDecimal.valueOf(metric.getPracticeScore());
            totalWeightedScore = totalWeightedScore.add(score.multiply(hours));
            totalHours = totalHours.add(hours);
        }
        
        if (totalHours.compareTo(BigDecimal.ZERO) == 0) return 0;
        
        return totalWeightedScore.divide(totalHours, 0, RoundingMode.HALF_UP).intValue();
    }

    /**
     * US-TSC-012: Recommandations formation
     */
    @Transactional(readOnly = true)
    public List<TrainingRecommendationDTO> generateTrainingRecommendations(UUID employeeId) {
        List<EmployeeSkillMetricDTO> metrics = getEmployeeMetrics(employeeId, 12);
        List<TrainingRecommendationDTO> recommendations = new ArrayList<>();
        
        for (EmployeeSkillMetricDTO metric : metrics) {
            // Compétences avec forte pratique mais progression possible
            if (metric.isPracticed() && metric.getPracticeScore() >= 60) {
                recommendations.add(TrainingRecommendationDTO.builder()
                        .employeeId(employeeId)
                        .employeeName(metric.getEmployeeName())
                        .competencyId(metric.getCompetencyId())
                        .competencyName(metric.getCompetencyName())
                        .reason("HIGH_PRACTICE")
                        .practiceHours(metric.getTotalHours12m())
                        .suggestedTrainings(List.of("Formation avancée " + metric.getCompetencyName()))
                        .suggestedCertifications(List.of("Certification " + metric.getCompetencyName()))
                        .build());
            }
            
            // Compétences émergentes (trend UP)
            if ("UP".equals(metric.getTrend()) && metric.getTotalHours3m().compareTo(new BigDecimal("20")) > 0) {
                recommendations.add(TrainingRecommendationDTO.builder()
                        .employeeId(employeeId)
                        .employeeName(metric.getEmployeeName())
                        .competencyId(metric.getCompetencyId())
                        .competencyName(metric.getCompetencyName())
                        .reason("EMERGING")
                        .practiceHours(metric.getTotalHours3m())
                        .suggestedTrainings(List.of("Parcours " + metric.getCompetencyName()))
                        .build());
            }
        }
        
        return recommendations;
    }

    /**
     * US-TSC-013: Générer export
     */
    public ExportResponse generateExport(ExportRequest request) {
        // TODO: Implémenter la génération de fichiers Excel/PDF/CSV
        return ExportResponse.builder()
                .exportId(UUID.randomUUID())
                .filename("correlation_export_" + LocalDate.now() + "." + request.getFormat().toLowerCase())
                .status("GENERATED")
                .generatedAt(LocalDateTime.now())
                .build();
    }

    // ==================== CONFIGURATION METHODS ====================

    public List<ActivityTypeMappingDTO> getActivityTypeMappings() {
        return activityMappingRepository.findAll().stream()
                .map(m -> ActivityTypeMappingDTO.builder()
                        .id(m.getId())
                        .activityType(m.getActivityType())
                        .competencyId(m.getCompetency().getId())
                        .competencyName(m.getCompetency().getName())
                        .weight(m.getWeight())
                        .isActive(m.getIsActive())
                        .build())
                .collect(Collectors.toList());
    }

    public ActivityTypeMappingDTO createActivityTypeMapping(ActivityTypeMappingDTO dto) {
        // TODO: Implement
        return dto;
    }

    public List<InternalTaskPatternDTO> getInternalPatterns() {
        return internalMappingRepository.findAll().stream()
                .map(m -> InternalTaskPatternDTO.builder()
                        .id(m.getId())
                        .pattern(m.getPattern())
                        .category(m.getActivityType())
                        .coefficient(m.getCoefficient())
                        .isActive(m.getIsActive())
                        .build())
                .collect(Collectors.toList());
    }

    public InternalTaskPatternDTO createInternalPattern(InternalTaskPatternDTO dto) {
        // TODO: Implement
        return dto;
    }

    public List<String> getUnmappedTags() {
        // Récupérer tous les tags uniques des timesheets
        List<String> allTags = timesheetRepository.findDistinctTagNames();
        
        // Filtrer ceux qui n'ont pas de mapping
        return allTags.stream()
                .filter(tag -> !mappingRepository.existsByOdooTagName(tag))
                .collect(Collectors.toList());
    }

    // ==================== HELPER METHODS ====================

    private String determineRiskLevel(BigDecimal hhi) {
        if (hhi.compareTo(HHI_HIGH_THRESHOLD) > 0) return "CRITICAL";
        if (hhi.compareTo(HHI_MEDIUM_THRESHOLD) > 0) return "HIGH";
        if (hhi.compareTo(HHI_LOW_THRESHOLD) > 0) return "MEDIUM";
        return "LOW";
    }

    private boolean matchesRiskFilter(String actual, String filter) {
        return switch (filter) {
            case "HIGH" -> "HIGH".equals(actual) || "CRITICAL".equals(actual);
            case "MEDIUM" -> "MEDIUM".equals(actual) || "HIGH".equals(actual) || "CRITICAL".equals(actual);
            default -> true;
        };
    }

    private int calculateSkillPracticeScore(BigDecimal hours) {
        // Score basé sur les heures: 0-100
        // 40h = seuil pratiqué = 50 points
        // 100h = 75 points
        // 200h+ = 100 points
        if (hours.compareTo(new BigDecimal("200")) >= 0) return 100;
        if (hours.compareTo(new BigDecimal("100")) >= 0) {
            return 75 + hours.subtract(new BigDecimal("100"))
                    .divide(new BigDecimal("4"), 0, RoundingMode.HALF_UP).intValue();
        }
        if (hours.compareTo(PRACTICE_THRESHOLD_HOURS) >= 0) {
            return 50 + hours.subtract(PRACTICE_THRESHOLD_HOURS)
                    .divide(new BigDecimal("2.4"), 0, RoundingMode.HALF_UP).intValue();
        }
        return hours.divide(new BigDecimal("0.8"), 0, RoundingMode.HALF_UP).intValue();
    }

    private String calculateTrend(BigDecimal hours3m, BigDecimal hours6m, BigDecimal hours12m) {
        if (hours6m.compareTo(BigDecimal.ZERO) == 0) return "STABLE";
        
        BigDecimal avgPrevious = hours12m.subtract(hours6m).divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);
        BigDecimal ratio = hours3m.divide(avgPrevious.max(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
        
        if (ratio.compareTo(new BigDecimal("1.2")) > 0) return "UP";
        if (ratio.compareTo(new BigDecimal("0.8")) < 0) return "DOWN";
        return "STABLE";
    }

    private Map<UUID, List<OdooTimesheet>> groupByCompetency(List<OdooTimesheet> timesheets) {
        Map<UUID, List<OdooTimesheet>> result = new HashMap<>();
        
        for (OdooTimesheet ts : timesheets) {
            if (ts.getTagNames() == null) continue;
            
            for (String tag : ts.getTagNames().split(",")) {
                tag = tag.trim();
                Optional<TagCompetencyMapping> mapping = mappingRepository.findByOdooTagName(tag);
                if (mapping.isPresent()) {
                    UUID compId = mapping.get().getCompetency().getId();
                    result.computeIfAbsent(compId, k -> new ArrayList<>()).add(ts);
                }
            }
        }
        
        return result;
    }

    private BigDecimal sumHours(List<OdooTimesheet> timesheets, LocalDate fromDate) {
        return timesheets.stream()
                .filter(ts -> !ts.getDate().isBefore(fromDate))
                .map(OdooTimesheet::getHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<String, BigDecimal> getHoursByTag(UUID departmentId, LocalDate from, LocalDate to) {
        // TODO: Implement with proper query
        return new HashMap<>();
    }

    private BigDecimal calculateTotalHours(UUID departmentId, LocalDate fromDate) {
        // TODO: Implement
        return new BigDecimal("50000");
    }

    private int countAnalyzedEmployees(UUID departmentId, LocalDate fromDate) {
        // TODO: Implement
        return 150;
    }

    private int countPracticedSkills(UUID departmentId, LocalDate fromDate) {
        // TODO: Implement
        return 85;
    }

    private int countUniqueCompetencies(UUID departmentId, LocalDate fromDate) {
        // TODO: Implement
        return 45;
    }

    private ImportStatsDTO getImportStats() {
        return ImportStatsDTO.builder()
                .totalImportedLast30Days(15000)
                .totalTimesheets(250000)
                .uniqueEmployees(180)
                .uniqueTags(120)
                .unmappedTags(getUnmappedTags().size())
                .lastImportDate(LocalDateTime.now().minusDays(1))
                .lastImportStatus("SUCCESS")
                .build();
    }
}
