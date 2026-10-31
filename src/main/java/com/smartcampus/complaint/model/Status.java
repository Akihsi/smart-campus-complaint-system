package com.smartcampus.complaint.model;

/**
 * Complaint lifecycle: Submitted -> In Progress -> Resolved.
 * A complaint can only move forward; a resolved complaint is closed.
 */
public enum Status {
    SUBMITTED("Submitted"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Forward-only transitions (an admin may go straight from Submitted to Resolved). */
    public boolean canTransitionTo(Status next) {
        return next != null && next.ordinal() > this.ordinal();
    }
}
