package com.epm.workflow.enums;

/**
 * Niveaux de validation dans le workflow organisationnel
 */
public enum ValidationLevel {
    N1_MANAGER("Niveau 1 - Manager", 1),
    N2_HR("Niveau 2 - RH/HRBP", 2),
    N3_DIRECTION("Niveau 3 - Direction Générale", 3);
    
    private final String label;
    private final int order;
    
    ValidationLevel(String label, int order) {
        this.label = label;
        this.order = order;
    }
    
    public String getLabel() {
        return label;
    }
    
    public int getOrder() {
        return order;
    }
    
    public ValidationLevel next() {
        return switch (this) {
            case N1_MANAGER -> N2_HR;
            case N2_HR -> N3_DIRECTION;
            case N3_DIRECTION -> null;
        };
    }
    
    public ValidationLevel previous() {
        return switch (this) {
            case N1_MANAGER -> null;
            case N2_HR -> N1_MANAGER;
            case N3_DIRECTION -> N2_HR;
        };
    }
}
