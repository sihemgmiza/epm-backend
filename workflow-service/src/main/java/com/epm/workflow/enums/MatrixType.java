package com.epm.workflow.enums;

/**
 * Types de matrices supportés par le workflow
 */
public enum MatrixType {
    SKILLS_MATRIX("Matrice des compétences"),
    RAM_MATRIX("Matrice d'évaluation des risques"),
    PROFILE_MATRIX("Profil métier"),
    OBJECTIVE_MATRIX("Objectifs SMART"),
    PROMOTION_REQUEST("Demande de promotion");
    
    private final String label;
    
    MatrixType(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}
