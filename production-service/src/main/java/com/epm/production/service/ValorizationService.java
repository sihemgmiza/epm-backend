package com.epm.production.service;

import com.epm.production.dto.*;
import com.epm.production.entity.Crma;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service de valorisation financière
 * Epic 18 - US-PM-012/013: Valorisation TND et USD
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ValorizationService {

    // Taux par défaut (à paramétrer via configuration)
    private static final BigDecimal DEFAULT_OVERHEAD_COEFFICIENT = new BigDecimal("1.35");
    private static final BigDecimal DEFAULT_TND_USD_RATE = new BigDecimal("0.32");

    private static final Map<String, BigDecimal> DEFAULT_HOURLY_RATES = Map.of(
        "DEVELOPER_JUNIOR", new BigDecimal("35.00"),
        "DEVELOPER_SENIOR", new BigDecimal("55.00"),
        "TECH_LEAD", new BigDecimal("75.00"),
        "QA_ENGINEER", new BigDecimal("40.00"),
        "BUSINESS_ANALYST", new BigDecimal("50.00"),
        "DEVOPS_ENGINEER", new BigDecimal("60.00"),
        "MANAGER", new BigDecimal("80.00")
    );

    /**
     * Calculer la valorisation d'un CRMA
     * US-PM-012: Coût direct TND
     * US-PM-013: Coût total USD
     */
    public ValorizationResponse calculateValorization(Crma crma) {
        log.info("Calculating valorization for CRMA {}", crma.getCrmaCode());

        BigDecimal costDirectTnd = calculateDirectCost(crma);
        BigDecimal overheadTnd = costDirectTnd.multiply(
            DEFAULT_OVERHEAD_COEFFICIENT.subtract(BigDecimal.ONE));
        BigDecimal costTotalTnd = costDirectTnd.add(overheadTnd);
        BigDecimal costTotalUsd = costTotalTnd.multiply(DEFAULT_TND_USD_RATE)
            .setScale(2, RoundingMode.HALF_UP);

        BigDecimal costPerHour = crma.getTotalLoggedHours() != null && 
            crma.getTotalLoggedHours().compareTo(BigDecimal.ZERO) > 0 ?
            costDirectTnd.divide(crma.getTotalLoggedHours(), 2, RoundingMode.HALF_UP) :
            BigDecimal.ZERO;

        BigDecimal costPerEtp = crma.getHeadcountEtp() != null &&
            crma.getHeadcountEtp().compareTo(BigDecimal.ZERO) > 0 ?
            costTotalTnd.divide(crma.getHeadcountEtp(), 2, RoundingMode.HALF_UP) :
            BigDecimal.ZERO;

        // Ventilation par stream
        Map<String, BigDecimal> costByStream = calculateCostByStream(crma, costDirectTnd);

        return ValorizationResponse.builder()
            .year(crma.getYear())
            .month(crma.getMonth())
            .scope(crma.getScope())
            .costDirectTnd(costDirectTnd)
            .overheadTnd(overheadTnd)
            .costTotalTnd(costTotalTnd)
            .costTotalUsd(costTotalUsd)
            .costPerHourTnd(costPerHour)
            .costPerEtpTnd(costPerEtp)
            .costByStream(costByStream)
            .build();
    }

    /**
     * Calculer le coût direct en TND
     */
    private BigDecimal calculateDirectCost(Crma crma) {
        // Calcul simplifié basé sur les heures et un taux moyen
        BigDecimal averageRate = new BigDecimal("50.00"); // Taux moyen pondéré
        return crma.getTotalLoggedHours() != null ?
            crma.getTotalLoggedHours().multiply(averageRate) :
            BigDecimal.ZERO;
    }

    /**
     * Calculer le coût par stream line
     */
    private Map<String, BigDecimal> calculateCostByStream(Crma crma, BigDecimal totalCost) {
        Map<String, BigDecimal> result = new HashMap<>();
        BigDecimal totalHours = crma.getTotalLoggedHours();

        if (totalHours == null || totalHours.compareTo(BigDecimal.ZERO) == 0) {
            return result;
        }

        if (crma.getHoursProduct() != null) {
            result.put("PRODUCT", calculateProportionalCost(crma.getHoursProduct(), totalHours, totalCost));
        }
        if (crma.getHoursClient() != null) {
            result.put("CLIENT", calculateProportionalCost(crma.getHoursClient(), totalHours, totalCost));
        }
        if (crma.getHoursSupport() != null) {
            result.put("SUPPORT", calculateProportionalCost(crma.getHoursSupport(), totalHours, totalCost));
        }
        if (crma.getHoursRd() != null) {
            result.put("RD", calculateProportionalCost(crma.getHoursRd(), totalHours, totalCost));
        }
        if (crma.getHoursInternal() != null) {
            result.put("INTERNAL", calculateProportionalCost(crma.getHoursInternal(), totalHours, totalCost));
        }

        return result;
    }

    private BigDecimal calculateProportionalCost(BigDecimal hours, BigDecimal totalHours, BigDecimal totalCost) {
        return hours.divide(totalHours, 4, RoundingMode.HALF_UP)
            .multiply(totalCost)
            .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Récupérer le taux horaire pour un profil
     */
    public BigDecimal getHourlyRate(String profile) {
        return DEFAULT_HOURLY_RATES.getOrDefault(profile, new BigDecimal("45.00"));
    }

    /**
     * Récupérer le taux de change TND/USD actuel
     */
    public BigDecimal getCurrentExchangeRate() {
        // TODO: Implement actual exchange rate retrieval
        return DEFAULT_TND_USD_RATE;
    }
}
