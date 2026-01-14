package com.epm.production.enums;

/**
 * Types de Stream Line pour la classification des heures
 * Epic 18 - Production Monitoring
 */
public enum StreamLine {
    PRODUCT("Product", true),
    CLIENT("Client", true),
    SUPPORT("Support", true),
    RD("R&D", true),
    INTERNAL("Internal", false);
    
    private final String label;
    private final boolean productive;
    
    StreamLine(String label, boolean productive) {
        this.label = label;
        this.productive = productive;
    }
    
    public String getLabel() {
        return label;
    }
    
    public boolean isProductive() {
        return productive;
    }
}
