package com.epm.evaluation.enums;

/**
 * États du workflow d'évaluation bipartite
 * Epic 16 - US-EMI-001: Workflow bipartite Manager ↔ Collaborateur
 */
public enum EvaluationStatus {
    DRAFT("Initiée"),
    SELF_EVAL_PENDING("Auto-évaluation en cours"),
    MGR_EVAL_PENDING("Évaluation manager en cours"),
    COMPARISON("Comparaison des évaluations"),
    ALERT_RH("Alerte RH - Écart significatif"),
    CONSOLIDATION("Consolidation en cours"),
    VALIDATED("Validée"),
    CANCELLED("Annulée");
    
    private final String label;
    
    EvaluationStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
    
    public boolean isFinal() {
        return this == VALIDATED || this == CANCELLED;
    }
    
    public boolean requiresEmployeeAction() {
        return this == SELF_EVAL_PENDING;
    }
    
    public boolean requiresManagerAction() {
        return this == MGR_EVAL_PENDING || this == COMPARISON || this == CONSOLIDATION;
    }
}
