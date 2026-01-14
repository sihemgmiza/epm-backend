package com.epm.workflow.enums;

/**
 * Actions possibles sur un workflow
 */
public enum WorkflowAction {
    SUBMIT("Soumettre"),
    VALIDATE("Valider"),
    RETURN("Retourner"),
    REJECT("Rejeter"),
    CANCEL("Annuler"),
    ESCALATE("Escalader"),
    COMMENT("Commenter");
    
    private final String label;
    
    WorkflowAction(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}
