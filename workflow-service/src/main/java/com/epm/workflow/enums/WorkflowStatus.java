package com.epm.workflow.enums;

/**
 * États du workflow de validation à 3 niveaux
 * BROUILLON → N1 Manager → N2 RH → N3 DG → VALIDÉ
 */
public enum WorkflowStatus {
    DRAFT("Brouillon"),
    PENDING_N1("En validation N1 - Manager"),
    PENDING_N2("En validation N2 - RH"),
    PENDING_N3("En validation N3 - Direction"),
    VALIDATED("Validé"),
    RETURNED("Retourné"),
    REJECTED("Rejeté"),
    CANCELLED("Annulé"),
    EXPIRED("Expiré");
    
    private final String label;
    
    WorkflowStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
    
    public boolean isFinal() {
        return this == VALIDATED || this == REJECTED || this == CANCELLED || this == EXPIRED;
    }
    
    public boolean isPending() {
        return this == PENDING_N1 || this == PENDING_N2 || this == PENDING_N3;
    }
}
