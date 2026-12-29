package com.smartcampus.complaint.model;

/** How urgent a complaint is. Declared from least to most urgent. */
public enum Priority {
    LOW("Low"),
    MEDIUM("Medium"),
    URGENT("Urgent");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
