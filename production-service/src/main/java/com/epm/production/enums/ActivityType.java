package com.epm.production.enums;

/**
 * Types d'activité pour l'analyse de la dispersion
 */
public enum ActivityType {
    EXECUTION("Exécution"),
    ANALYSIS("Analyse"),
    DESIGN("Conception"),
    REVIEW("Revue"),
    SUPPORT("Support"),
    CORRECTION("Correction");
    
    private final String label;
    
    ActivityType(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}
