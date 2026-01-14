package com.epm.production.enums;

/**
 * États du CRMA
 * Epic 18 - RG-PM-16, RG-PM-17
 */
public enum CrmaStatus {
    DRAFT("Brouillon"),
    GENERATED("Généré"),
    PENDING_VALIDATION("En attente de validation"),
    VALIDATED("Validé"),
    ARCHIVED("Archivé");
    
    private final String label;
    
    CrmaStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
    
    public boolean isEditable() {
        return this == DRAFT || this == GENERATED;
    }
    
    public boolean isFinal() {
        return this == VALIDATED || this == ARCHIVED;
    }
}
