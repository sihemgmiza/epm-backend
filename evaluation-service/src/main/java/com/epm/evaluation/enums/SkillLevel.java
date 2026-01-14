package com.epm.evaluation.enums;

/**
 * Niveaux de compétence (échelle 1-5)
 * RG-COMP-01: Échelle 5 niveaux
 */
public enum SkillLevel {
    BEGINNER(1, "Débutant", "Connaissance de base, nécessite supervision"),
    JUNIOR(2, "Junior", "Capable d'exécuter avec guidance"),
    CONFIRMED(3, "Confirmé", "Autonome sur les tâches standards"),
    SENIOR(4, "Senior", "Expert, capable de former les autres"),
    EXPERT(5, "Expert", "Référent, innovation et vision stratégique");
    
    private final int value;
    private final String label;
    private final String description;
    
    SkillLevel(int value, String label, String description) {
        this.value = value;
        this.label = label;
        this.description = description;
    }
    
    public int getValue() {
        return value;
    }
    
    public String getLabel() {
        return label;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static SkillLevel fromValue(int value) {
        for (SkillLevel level : values()) {
            if (level.value == value) {
                return level;
            }
        }
        throw new IllegalArgumentException("Invalid skill level: " + value);
    }
    
    /**
     * Calculer l'écart entre deux niveaux
     */
    public int gapWith(SkillLevel other) {
        return Math.abs(this.value - other.value);
    }
}
