package com.smartcampus.complaint.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatusTest {

    @Test
    @DisplayName("Submitted can move to In Progress or Resolved")
    void submittedMovesForward() {
        assertTrue(Status.SUBMITTED.canTransitionTo(Status.IN_PROGRESS));
        assertTrue(Status.SUBMITTED.canTransitionTo(Status.RESOLVED));
    }

    @Test
    @DisplayName("In Progress can only move to Resolved")
    void inProgressMovesToResolved() {
        assertTrue(Status.IN_PROGRESS.canTransitionTo(Status.RESOLVED));
        assertFalse(Status.IN_PROGRESS.canTransitionTo(Status.SUBMITTED));
    }

    @Test
    @DisplayName("Resolved is final")
    void resolvedIsFinal() {
        for (Status s : Status.values()) {
            assertFalse(Status.RESOLVED.canTransitionTo(s));
        }
    }

    @Test
    @DisplayName("A status cannot transition to itself or to null")
    void noSelfOrNullTransition() {
        assertFalse(Status.SUBMITTED.canTransitionTo(Status.SUBMITTED));
        assertFalse(Status.SUBMITTED.canTransitionTo(null));
    }
}
