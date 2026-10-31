package com.smartcampus.complaint.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintTest {

    private Complaint complaint;

    @BeforeEach
    void setUp() {
        Student student = new Student("Test Student", "R1", "t@example.com", "hash");
        complaint = new Complaint("Fan broken", "The ceiling fan in room 204 is not working",
                Category.CLASSROOM_INFRASTRUCTURE, "Block A, Room 204", student);
    }

    @Test
    @DisplayName("A new complaint starts as Submitted")
    void startsSubmitted() {
        assertEquals(Status.SUBMITTED, complaint.getStatus());
        assertNull(complaint.getResolvedAt());
    }

    @Test
    @DisplayName("Changing status stores remarks")
    void changeStatusStoresRemarks() {
        complaint.changeStatus(Status.IN_PROGRESS, "  Electrician assigned  ");
        assertEquals(Status.IN_PROGRESS, complaint.getStatus());
        assertEquals("Electrician assigned", complaint.getAdminRemarks());
    }

    @Test
    @DisplayName("Resolving sets the resolved timestamp")
    void resolvingSetsTimestamp() {
        complaint.changeStatus(Status.RESOLVED, null);
        assertNotNull(complaint.getResolvedAt());
    }

    @Test
    @DisplayName("Backward or repeated status change is rejected")
    void invalidTransitionRejected() {
        complaint.changeStatus(Status.IN_PROGRESS, null);
        assertThrows(IllegalStateException.class, () -> complaint.changeStatus(Status.SUBMITTED, null));
        assertThrows(IllegalStateException.class, () -> complaint.changeStatus(Status.IN_PROGRESS, null));
    }
}
