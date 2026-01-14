package com.epm.production.service;

import com.epm.common.exception.EpmException;
import com.epm.production.dto.*;
import com.epm.production.entity.*;
import com.epm.production.enums.*;
import com.epm.production.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service de production et CRMA
 * Epic 18 - Production Monitoring
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductionService {

    private final CrmaRepository crmaRepository;
    private final TimesheetDataService timesheetDataService;
    private final ValorizationService valorizationService;

    private static final BigDecimal PRODUCTIVITY_TARGET = new BigDecimal("85.00");
    private static final BigDecimal OCCUPATION_TARGET = new BigDecimal("90.00");
    private static final int HOURS_PER_DAY = 8;

    /**
     * Générer le CRMA pour une période
     * US-PM-001: Génération automatique du CRMA
     */
    @Transactional
    public CrmaResponse generateCrma(GenerateCrmaRequest request, UUID generatedBy) {
        log.info("Generating CRMA for {}/{} - Scope: {}", request.getYear(), request.getMonth(), request.getScope());

        // Vérifier que les timesheets sont validées (RG-PM-01)
        if (!timesheetDataService.areTimesheetsValidated(request.getYear(), request.getMonth())) {
            throw EpmException.businessRule("RG-PM-01", "CRMA can only be generated on validated timesheets");
        }

        // Calculer la période
        YearMonth yearMonth = YearMonth.of(request.getYear(), request.getMonth());
        LocalDate periodStart = yearMonth.atDay(1);
        LocalDate periodEnd = yearMonth.atEndOfMonth();

        // Calculer les jours ouvrés
        int workingDays = calculateWorkingDays(periodStart, periodEnd);

        // Récupérer les données de timesheet
        TimesheetAggregation aggregation = timesheetDataService.aggregateTimesheets(
            request.getYear(), request.getMonth(), request.getScope(), request.getScopeId());

        // Créer le CRMA
        Crma crma = Crma.builder()
            .year(request.getYear())
            .month(request.getMonth())
            .periodStart(periodStart)
            .periodEnd(periodEnd)
            .scope(request.getScope())
            .scopeId(request.getScopeId())
            .scopeName(aggregation.getScopeName())
            .departmentId(aggregation.getDepartmentId())
            .departmentName(aggregation.getDepartmentName())
            .workingDays(workingDays)
            .headcount(aggregation.getHeadcount())
            .headcountEtp(aggregation.getHeadcountEtp())
            .status(CrmaStatus.GENERATED)
            .generatedAt(LocalDateTime.now())
            .generatedBy(generatedBy)
            .build();

        // Calculer les capacités
        calculateCapacity(crma, aggregation);

        // Calculer les heures par stream
        calculateHoursByStream(crma, aggregation);

        // Calculer les KPIs
        crma.calculateKpis();

        // Ajouter les détails par collaborateur si demandé
        if (request.isIncludeDetails()) {
            addCrmaDetails(crma, aggregation);
        }

        crma = crmaRepository.save(crma);

        log.info("CRMA generated: {} with productivity {}%", crma.getCrmaCode(), crma.getProductivityRate());
        return mapToResponse(crma);
    }

    /**
     * Valider le CRMA
     * RG-PM-16: Seul DG/PMO peut valider
     */
    @Transactional
    public CrmaResponse validateCrma(UUID crmaId, UUID validatedBy) {
        Crma crma = getCrmaOrThrow(crmaId);

        if (crma.getStatus().isFinal()) {
            throw EpmException.badRequest("CRMA is already finalized");
        }

        crma.setStatus(CrmaStatus.VALIDATED);
        crma.setValidatedAt(LocalDateTime.now());
        crma.setValidatedBy(validatedBy);

        crma = crmaRepository.save(crma);
        log.info("CRMA {} validated by {}", crma.getCrmaCode(), validatedBy);

        return mapToResponse(crma);
    }

    /**
     * Récupérer le dashboard des KPIs
     * US-PM-005: Dashboard KPIs de productivité
     */
    @Transactional(readOnly = true)
    public KpiDashboardResponse getKpiDashboard(KpiFilterRequest filter) {
        Crma currentCrma = crmaRepository.findSiteCrma(filter.getYear(), filter.getMonth())
            .orElseThrow(() -> EpmException.notFound("CRMA", 
                String.format("%d/%02d", filter.getYear(), filter.getMonth())));

        // Récupérer le CRMA du mois précédent pour comparaison
        int prevMonth = filter.getMonth() == 1 ? 12 : filter.getMonth() - 1;
        int prevYear = filter.getMonth() == 1 ? filter.getYear() - 1 : filter.getYear();
        Optional<Crma> previousCrma = crmaRepository.findSiteCrma(prevYear, prevMonth);

        return KpiDashboardResponse.builder()
            .year(filter.getYear())
            .month(filter.getMonth())
            .scope("SITE")
            .productivityRate(currentCrma.getProductivityRate())
            .productivityTarget(PRODUCTIVITY_TARGET)
            .occupationRate(currentCrma.getOccupationRate())
            .occupationTarget(OCCUPATION_TARGET)
            .availabilityRate(currentCrma.getAvailabilityRate())
            .productivityVariation(calculateVariation(
                currentCrma.getProductivityRate(), 
                previousCrma.map(Crma::getProductivityRate).orElse(null)))
            .occupationVariation(calculateVariation(
                currentCrma.getOccupationRate(),
                previousCrma.map(Crma::getOccupationRate).orElse(null)))
            .productivityStatus(getKpiStatus(currentCrma.getProductivityRate(), PRODUCTIVITY_TARGET))
            .occupationStatus(getKpiStatus(currentCrma.getOccupationRate(), OCCUPATION_TARGET))
            .streamDistribution(currentCrma.getStreamBreakdown())
            .build();
    }

    /**
     * Récupérer la tendance sur 12 mois
     * US-PM-008: Trend de productivité
     */
    @Transactional(readOnly = true)
    public TrendResponse getProductivityTrend(Integer year, String scope) {
        List<Crma> yearlyData = crmaRepository.findYearlyTrend(year, scope);

        List<MonthlyKpi> monthlyKpis = yearlyData.stream()
            .map(c -> MonthlyKpi.builder()
                .month(c.getMonth())
                .monthName(getMonthName(c.getMonth()))
                .productivityRate(c.getProductivityRate())
                .occupationRate(c.getOccupationRate())
                .availabilityRate(c.getAvailabilityRate())
                .headcount(c.getHeadcount())
                .build())
            .collect(Collectors.toList());

        BigDecimal avgProductivity = yearlyData.stream()
            .map(Crma::getProductivityRate)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(Math.max(1, yearlyData.size())), 2, RoundingMode.HALF_UP);

        return TrendResponse.builder()
            .year(year)
            .monthlyData(monthlyKpis)
            .averageProductivity(avgProductivity)
            .trend(calculateTrend(monthlyKpis))
            .build();
    }

    /**
     * Récupérer la dispersion par Stream Line
     * US-PM-009: Dispersion par Stream Line
     */
    @Transactional(readOnly = true)
    public DispersionResponse getStreamDispersion(Integer year, Integer month, UUID departmentId) {
        Crma crma = departmentId != null ?
            crmaRepository.findByYearAndMonthAndScopeAndScopeId(year, month, "DEPARTMENT", departmentId)
                .orElseThrow(() -> EpmException.notFound("CRMA", "Department CRMA not found")) :
            crmaRepository.findSiteCrma(year, month)
                .orElseThrow(() -> EpmException.notFound("CRMA", "Site CRMA not found"));

        BigDecimal totalHours = crma.getProductiveHours() != null ? crma.getProductiveHours() : BigDecimal.ZERO;

        List<DispersionItem> items = Arrays.asList(
            createDispersionItem("PRODUCT", "Produit", crma.getHoursProduct(), totalHours),
            createDispersionItem("CLIENT", "Client", crma.getHoursClient(), totalHours),
            createDispersionItem("SUPPORT", "Support", crma.getHoursSupport(), totalHours),
            createDispersionItem("RD", "R&D", crma.getHoursRd(), totalHours),
            createDispersionItem("INTERNAL", "Interne", crma.getHoursInternal(), totalHours)
        );

        return DispersionResponse.builder()
            .dimensionType("STREAM_LINE")
            .items(items)
            .totalHours(totalHours)
            .build();
    }

    // ==================== Helper Methods ====================

    private void calculateCapacity(Crma crma, TimesheetAggregation agg) {
        BigDecimal grossCapacity = crma.getHeadcountEtp()
            .multiply(BigDecimal.valueOf(crma.getWorkingDays()))
            .multiply(BigDecimal.valueOf(HOURS_PER_DAY));
        crma.setGrossCapacityHours(grossCapacity);
        crma.setGrossCapacityDays(grossCapacity.divide(BigDecimal.valueOf(HOURS_PER_DAY), 2, RoundingMode.HALF_UP));

        crma.setAbsenceHours(agg.getAbsenceHours());
        crma.setHolidayHours(agg.getHolidayHours());
        crma.setExtraWorkingHours(agg.getExtraWorkingHours());

        BigDecimal netCapacity = grossCapacity
            .subtract(agg.getAbsenceHours())
            .subtract(agg.getHolidayHours())
            .add(agg.getExtraWorkingHours());
        crma.setNetCapacityHours(netCapacity);
    }

    private void calculateHoursByStream(Crma crma, TimesheetAggregation agg) {
        crma.setHoursProduct(agg.getHoursByStream().getOrDefault("PRODUCT", BigDecimal.ZERO));
        crma.setHoursClient(agg.getHoursByStream().getOrDefault("CLIENT", BigDecimal.ZERO));
        crma.setHoursSupport(agg.getHoursByStream().getOrDefault("SUPPORT", BigDecimal.ZERO));
        crma.setHoursRd(agg.getHoursByStream().getOrDefault("RD", BigDecimal.ZERO));
        crma.setHoursInternal(agg.getHoursByStream().getOrDefault("INTERNAL", BigDecimal.ZERO));

        BigDecimal productive = crma.getHoursProduct()
            .add(crma.getHoursClient())
            .add(crma.getHoursSupport())
            .add(crma.getHoursRd());
        crma.setProductiveHours(productive);
        crma.setTotalLoggedHours(productive.add(crma.getHoursInternal()));
        crma.setStreamBreakdown(agg.getHoursByStream());
    }

    private void addCrmaDetails(Crma crma, TimesheetAggregation agg) {
        for (EmployeeTimesheet emp : agg.getEmployeeTimesheets()) {
            CrmaDetail detail = CrmaDetail.builder()
                .employeeId(emp.getEmployeeId())
                .employeeName(emp.getEmployeeName())
                .jobTitle(emp.getJobTitle())
                .departmentId(emp.getDepartmentId())
                .squadId(emp.getSquadId())
                .etpRatio(emp.getEtpRatio())
                .grossCapacity(emp.getGrossCapacity())
                .absenceHours(emp.getAbsenceHours())
                .netCapacity(emp.getNetCapacity())
                .hoursProduct(emp.getHoursByStream().getOrDefault("PRODUCT", BigDecimal.ZERO))
                .hoursClient(emp.getHoursByStream().getOrDefault("CLIENT", BigDecimal.ZERO))
                .hoursSupport(emp.getHoursByStream().getOrDefault("SUPPORT", BigDecimal.ZERO))
                .hoursRd(emp.getHoursByStream().getOrDefault("RD", BigDecimal.ZERO))
                .hoursInternal(emp.getHoursByStream().getOrDefault("INTERNAL", BigDecimal.ZERO))
                .totalLogged(emp.getTotalLogged())
                .extraWorkingHours(emp.getExtraWorkingHours())
                .build();

            detail.setProductiveHours(detail.getHoursProduct()
                .add(detail.getHoursClient())
                .add(detail.getHoursSupport())
                .add(detail.getHoursRd()));
            detail.calculateRates();
            detail.setCrma(crma);
            crma.getDetails().add(detail);
        }
    }

    private int calculateWorkingDays(LocalDate start, LocalDate end) {
        int count = 0;
        LocalDate date = start;
        while (!date.isAfter(end)) {
            if (date.getDayOfWeek().getValue() < 6) count++;
            date = date.plusDays(1);
        }
        return count;
    }

    private BigDecimal calculateVariation(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) return null;
        return current.subtract(previous);
    }

    private String getKpiStatus(BigDecimal value, BigDecimal target) {
        if (value == null) return "UNKNOWN";
        BigDecimal threshold75 = target.multiply(BigDecimal.valueOf(0.88));
        if (value.compareTo(target) >= 0) return "GREEN";
        if (value.compareTo(threshold75) >= 0) return "ORANGE";
        return "RED";
    }

    private String calculateTrend(List<MonthlyKpi> data) {
        if (data.size() < 3) return "STABLE";
        List<BigDecimal> rates = data.stream()
            .map(MonthlyKpi::getProductivityRate)
            .filter(Objects::nonNull)
            .toList();
        if (rates.size() < 3) return "STABLE";
        BigDecimal first = rates.get(0);
        BigDecimal last = rates.get(rates.size() - 1);
        BigDecimal diff = last.subtract(first);
        if (diff.compareTo(BigDecimal.valueOf(2)) > 0) return "UP";
        if (diff.compareTo(BigDecimal.valueOf(-2)) < 0) return "DOWN";
        return "STABLE";
    }

    private DispersionItem createDispersionItem(String code, String label, BigDecimal hours, BigDecimal total) {
        BigDecimal safeHours = hours != null ? hours : BigDecimal.ZERO;
        BigDecimal percentage = total.compareTo(BigDecimal.ZERO) > 0 ?
            safeHours.divide(total, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)) :
            BigDecimal.ZERO;
        return DispersionItem.builder()
            .category(code)
            .categoryLabel(label)
            .hours(safeHours)
            .percentage(percentage)
            .build();
    }

    private String getMonthName(int month) {
        return java.time.Month.of(month).getDisplayName(
            java.time.format.TextStyle.SHORT, java.util.Locale.FRENCH);
    }

    private Crma getCrmaOrThrow(UUID id) {
        return crmaRepository.findById(id)
            .orElseThrow(() -> EpmException.notFound("CRMA", id));
    }

    private CrmaResponse mapToResponse(Crma crma) {
        return CrmaResponse.builder()
            .id(crma.getId())
            .crmaCode(crma.getCrmaCode())
            .year(crma.getYear())
            .month(crma.getMonth())
            .periodStart(crma.getPeriodStart())
            .periodEnd(crma.getPeriodEnd())
            .scope(crma.getScope())
            .scopeName(crma.getScopeName())
            .departmentId(crma.getDepartmentId())
            .departmentName(crma.getDepartmentName())
            .workingDays(crma.getWorkingDays())
            .headcount(crma.getHeadcount())
            .headcountEtp(crma.getHeadcountEtp())
            .grossCapacityHours(crma.getGrossCapacityHours())
            .netCapacityHours(crma.getNetCapacityHours())
            .hoursProduct(crma.getHoursProduct())
            .hoursClient(crma.getHoursClient())
            .hoursSupport(crma.getHoursSupport())
            .hoursRd(crma.getHoursRd())
            .hoursInternal(crma.getHoursInternal())
            .productiveHours(crma.getProductiveHours())
            .totalLoggedHours(crma.getTotalLoggedHours())
            .extraWorkingHours(crma.getExtraWorkingHours())
            .productivityRate(crma.getProductivityRate())
            .occupationRate(crma.getOccupationRate())
            .availabilityRate(crma.getAvailabilityRate())
            .status(crma.getStatus())
            .generatedAt(crma.getGeneratedAt())
            .validatedAt(crma.getValidatedAt())
            .streamBreakdown(crma.getStreamBreakdown())
            .build();
    }

    /**
     * Récupérer un CRMA par ID
     */
    @Transactional(readOnly = true)
    public CrmaResponse getCrma(UUID crmaId) {
        Crma crma = crmaRepository.findById(crmaId)
            .orElseThrow(() -> EpmException.notFound("CRMA", crmaId));
        return mapToResponse(crma);
    }

    /**
     * Lister les CRMAs
     */
    @Transactional(readOnly = true)
    public Page<CrmaResponse> listCrmas(Integer year, UUID departmentId, Pageable pageable) {
        return crmaRepository.findAll(pageable).map(this::mapToResponse);
    }

    /**
     * Exporter un CRMA
     */
    public byte[] exportCrma(UUID crmaId, String format) {
        log.info("Exporting CRMA {} as {}", crmaId, format);
        return new byte[0]; // Placeholder
    }

    /**
     * Récupérer la dispersion d'activité
     */
    @Transactional(readOnly = true)
    public DispersionResponse getActivityDispersion(Integer year, Integer month, UUID departmentId) {
        return DispersionResponse.builder()
            .dimensionType("ACTIVITY")
            .periodLabel(String.format("%02d/%d", month, year))
            .build();
    }

    /**
     * Récupérer la valorisation
     */
    @Transactional(readOnly = true)
    public ValorizationResponse getValorization(Integer year, Integer month, UUID departmentId) {
        return ValorizationResponse.builder()
            .year(year)
            .month(month)
            .periodLabel(String.format("%02d/%d", month, year))
            .build();
    }

    /**
     * Récupérer les alertes de production
     */
    @Transactional(readOnly = true)
    public Page<ProductionAlertResponse> getAlerts(String type, Boolean unacknowledged, Pageable pageable) {
        return Page.empty(pageable);
    }

    /**
     * Acquitter une alerte
     */
    @Transactional
    public void acknowledgeAlert(UUID alertId, UUID acknowledgedBy) {
        log.info("Acknowledging alert {} by {}", alertId, acknowledgedBy);
    }

    // Inner classes for aggregation
    @lombok.Data @lombok.Builder
    public static class TimesheetAggregation {
        private String scopeName;
        private UUID departmentId;
        private String departmentName;
        private int headcount;
        private BigDecimal headcountEtp;
        private BigDecimal absenceHours;
        private BigDecimal holidayHours;
        private BigDecimal extraWorkingHours;
        private Map<String, BigDecimal> hoursByStream;
        private List<EmployeeTimesheet> employeeTimesheets;
    }

    @lombok.Data @lombok.Builder
    public static class EmployeeTimesheet {
        private UUID employeeId;
        private String employeeName;
        private String jobTitle;
        private UUID departmentId;
        private UUID squadId;
        private BigDecimal etpRatio;
        private BigDecimal grossCapacity;
        private BigDecimal absenceHours;
        private BigDecimal netCapacity;
        private BigDecimal totalLogged;
        private BigDecimal extraWorkingHours;
        private Map<String, BigDecimal> hoursByStream;
    }
}
