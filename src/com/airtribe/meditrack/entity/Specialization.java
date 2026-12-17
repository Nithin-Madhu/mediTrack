package com.airtribe.meditrack.entity;

public enum Specialization {
    GENERAL_PHYSICIAN("General Physician"),
    CARDIOLOGY("Cardiology"),
    DERMATOLOGY("Dermatology"),
    ORTHOPEDICS("Orthopedics"),
    PEDIATRICS("Pediatrics"),
    NEUROLOGY("Neurology");

    private final String displayName;

    Specialization(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}