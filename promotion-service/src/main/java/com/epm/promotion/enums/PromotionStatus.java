package com.epm.promotion.enums;

/**
 * Statuts d'une demande de promotion
 * Epic 17 - Promotion Step Ladder
 */
public enum PromotionStatus {
    PROPOSED("Proposée"),
    BLOCKED("Bloquée - Gap trop important"),
    VALIDATED("Validée"),
    IN_PROGRESS("En cours - Objectifs définis"),
    COMPLETED("Complétée - Promotion effective"),
    CANCELLED("Annulée");
    
    private final String label;
    
    PromotionStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
    
    public boolean isFinal() {
        return this == COMPLETED || this == CANCELLED;
    }
    
    public boolean isActive() {
        return this == VALIDATED || this == IN_PROGRESS;
    }
}
