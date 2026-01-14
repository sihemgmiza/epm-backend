package com.epm.evaluation.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service pour l'export des évaluations
 * US-EMI-008: Export PDF/Excel des évaluations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationExportService {

    /**
     * Exporter une évaluation au format demandé
     */
    public byte[] exportEvaluation(UUID evaluationId, String format) {
        log.info("Exporting evaluation {} as {}", evaluationId, format);
        // TODO: Implement actual export logic
        return new byte[0]; // Placeholder
    }
}
