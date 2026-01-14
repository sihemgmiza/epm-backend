package com.epm.production.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * Service d'intégration avec les données Odoo Timesheet
 * Epic 18 - RG-PM-01: CRMA générable uniquement sur timesheets validées
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TimesheetDataService {

    // TODO: Inject OdooIntegrationClient when available

    /**
     * Vérifier si les timesheets sont validées pour la période
     * RG-PM-01
     */
    public boolean areTimesheetsValidated(Integer year, Integer month) {
        log.info("Checking timesheet validation for {}/{}", year, month);
        // TODO: Call Odoo API to verify timesheet status
        // For now, return true for development
        return true;
    }

    /**
     * Agréger les données de timesheet pour la période et le périmètre
     */
    public ProductionService.TimesheetAggregation aggregateTimesheets(
            Integer year, Integer month, String scope, UUID scopeId) {
        log.info("Aggregating timesheets for {}/{} - Scope: {} ({})", year, month, scope, scopeId);

        // TODO: Implement actual Odoo data retrieval
        // This is mock data for development

        Map<String, BigDecimal> hoursByStream = new HashMap<>();
        hoursByStream.put("PRODUCT", new BigDecimal("2500.00"));
        hoursByStream.put("CLIENT", new BigDecimal("1800.00"));
        hoursByStream.put("SUPPORT", new BigDecimal("800.00"));
        hoursByStream.put("RD", new BigDecimal("500.00"));
        hoursByStream.put("INTERNAL", new BigDecimal("600.00"));

        List<ProductionService.EmployeeTimesheet> employeeTimesheets = generateMockEmployeeData();

        return ProductionService.TimesheetAggregation.builder()
            .scopeName(scope.equals("SITE") ? "Site Principal" : "Département " + scopeId)
            .departmentId(scopeId)
            .departmentName("Développement")
            .headcount(50)
            .headcountEtp(new BigDecimal("48.5"))
            .absenceHours(new BigDecimal("320.00"))
            .holidayHours(new BigDecimal("80.00"))
            .extraWorkingHours(new BigDecimal("40.00"))
            .hoursByStream(hoursByStream)
            .employeeTimesheets(employeeTimesheets)
            .build();
    }

    /**
     * Récupérer les heures par type d'activité
     */
    public Map<String, BigDecimal> getHoursByActivityType(Integer year, Integer month, UUID scopeId) {
        Map<String, BigDecimal> result = new HashMap<>();
        result.put("EXECUTION", new BigDecimal("3500.00"));
        result.put("ANALYSIS", new BigDecimal("800.00"));
        result.put("DESIGN", new BigDecimal("600.00"));
        result.put("REVIEW", new BigDecimal("400.00"));
        result.put("SUPPORT", new BigDecimal("500.00"));
        result.put("CORRECTION", new BigDecimal("400.00"));
        return result;
    }

    /**
     * Détecter les Extra Working Days (week-ends/fériés travaillés)
     * US-PM-004
     */
    public List<ExtraWorkingDay> detectExtraWorkingDays(Integer year, Integer month) {
        log.info("Detecting extra working days for {}/{}", year, month);
        // TODO: Implement actual detection from Odoo data
        return List.of();
    }

    private List<ProductionService.EmployeeTimesheet> generateMockEmployeeData() {
        List<ProductionService.EmployeeTimesheet> list = new ArrayList<>();
        String[] names = {"Alice Martin", "Bob Dupont", "Claire Bernard", "David Thomas", "Emma Wilson"};
        String[] titles = {"Développeur Senior", "QA Engineer", "Tech Lead", "Business Analyst", "DevOps Engineer"};

        for (int i = 0; i < names.length; i++) {
            Map<String, BigDecimal> hours = new HashMap<>();
            hours.put("PRODUCT", new BigDecimal(100 + (i * 20)));
            hours.put("CLIENT", new BigDecimal(60 + (i * 10)));
            hours.put("SUPPORT", new BigDecimal(20));
            hours.put("INTERNAL", new BigDecimal(12));

            list.add(ProductionService.EmployeeTimesheet.builder()
                .employeeId(UUID.randomUUID())
                .employeeName(names[i])
                .jobTitle(titles[i])
                .departmentId(UUID.randomUUID())
                .etpRatio(BigDecimal.ONE)
                .grossCapacity(new BigDecimal("160.00"))
                .absenceHours(new BigDecimal(8 + i))
                .netCapacity(new BigDecimal(152 - i))
                .totalLogged(new BigDecimal(150 - i))
                .extraWorkingHours(BigDecimal.ZERO)
                .hoursByStream(hours)
                .build());
        }
        return list;
    }

    @lombok.Data @lombok.Builder
    public static class ExtraWorkingDay {
        private UUID employeeId;
        private String employeeName;
        private java.time.LocalDate date;
        private String dayType; // SATURDAY, SUNDAY, HOLIDAY
        private BigDecimal hoursWorked;
    }
}
