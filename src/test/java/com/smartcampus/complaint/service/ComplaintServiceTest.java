package com.smartcampus.complaint.service;

import com.smartcampus.complaint.dto.ComplaintRequest;
import com.smartcampus.complaint.dto.RegisterRequest;
import com.smartcampus.complaint.dto.StatsResponse;
import com.smartcampus.complaint.exception.InvalidOperationException;
import com.smartcampus.complaint.exception.ResourceNotFoundException;
import com.smartcampus.complaint.model.Category;
import com.smartcampus.complaint.model.Complaint;
import com.smartcampus.complaint.model.Status;
import com.smartcampus.complaint.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ComplaintServiceTest {

    @Autowired
    private ComplaintService complaintService;
    @Autowired
    private StudentService studentService;

    private Student student;
    private Student otherStudent;

    @BeforeEach
    void setUp() {
        student = studentService.register(new RegisterRequest("Asha", "R1", "asha@example.com", "secret123"));
        otherStudent = studentService.register(new RegisterRequest("Ravi", "R2", "ravi@example.com", "secret123"));
    }

    private ComplaintRequest request(String title, Category category) {
        return new ComplaintRequest(title, "Detailed description of the problem", category, "Library, 2nd floor");
    }

    // ---- Complaint creation ------------------------------------------------

    @Test
    @DisplayName("Creating a complaint stores it as Submitted with a timestamp")
    void createComplaint() {
        Complaint c = complaintService.create(student.getId(), request("Wi-Fi down", Category.WIFI_CONNECTIVITY));

        assertNotNull(c.getId());
        assertEquals(Status.SUBMITTED, c.getStatus());
        assertEquals(Category.WIFI_CONNECTIVITY, c.getCategory());
        assertEquals("Library, 2nd floor", c.getLocation());
        assertNotNull(c.getCreatedAt());
        assertEquals(student.getId(), c.getStudent().getId());
    }

    @Test
    @DisplayName("Creating a complaint for an unknown student fails")
    void createForUnknownStudent() {
        assertThrows(ResourceNotFoundException.class,
                () -> complaintService.create(999_999L, request("Wi-Fi down", Category.WIFI_CONNECTIVITY)));
    }

    // ---- Complaint validation ---------------------------------------------

    @Test
    @DisplayName("Blank title is rejected")
    void blankTitle() {
        assertThrows(InvalidOperationException.class,
                () -> complaintService.create(student.getId(), request("   ", Category.WIFI_CONNECTIVITY)));
    }

    @Test
    @DisplayName("Too-short description is rejected")
    void shortDescription() {
        ComplaintRequest req = new ComplaintRequest("Title", "short", Category.WIFI_CONNECTIVITY, "Hostel");
        assertThrows(InvalidOperationException.class, () -> complaintService.create(student.getId(), req));
    }

    @Test
    @DisplayName("Missing category or location is rejected")
    void missingCategoryOrLocation() {
        ComplaintRequest noCategory = new ComplaintRequest("Title", "A long enough description", null, "Hostel");
        ComplaintRequest noLocation = new ComplaintRequest("Title", "A long enough description", Category.CAMPUS_FACILITIES, " ");
        assertThrows(InvalidOperationException.class, () -> complaintService.create(student.getId(), noCategory));
        assertThrows(InvalidOperationException.class, () -> complaintService.create(student.getId(), noLocation));
    }

    // ---- Complaint retrieval ----------------------------------------------

    @Test
    @DisplayName("A student sees only their own complaints, newest first")
    void retrieveOwnComplaints() {
        Complaint first = complaintService.create(student.getId(), request("First", Category.CAMPUS_FACILITIES));
        Complaint second = complaintService.create(student.getId(), request("Second", Category.ELECTRICITY_WATER));
        complaintService.create(otherStudent.getId(), request("Not mine", Category.CAMPUS_FACILITIES));

        List<Complaint> mine = complaintService.findByStudent(student.getId());

        assertEquals(2, mine.size());
        assertEquals(second.getId(), mine.get(0).getId());
        assertEquals(first.getId(), mine.get(1).getId());
    }

    @Test
    @DisplayName("A student cannot open another student's complaint")
    void cannotViewOthersComplaint() {
        Complaint c = complaintService.create(otherStudent.getId(), request("Private", Category.CAMPUS_FACILITIES));
        assertThrows(ResourceNotFoundException.class,
                () -> complaintService.findForStudent(c.getId(), student.getId()));
        assertEquals(c.getId(), complaintService.findForStudent(c.getId(), otherStudent.getId()).getId());
    }

    @Test
    @DisplayName("Admin can filter by category and status")
    void adminFilters() {
        Complaint wifi = complaintService.create(student.getId(), request("Wi-Fi", Category.WIFI_CONNECTIVITY));
        complaintService.create(student.getId(), request("Water", Category.ELECTRICITY_WATER));
        complaintService.updateStatus(wifi.getId(), Status.IN_PROGRESS, null);

        assertEquals(2, complaintService.search(null, null).size());
        assertEquals(1, complaintService.search(Category.WIFI_CONNECTIVITY, null).size());
        assertEquals(1, complaintService.search(null, Status.IN_PROGRESS).size());
        assertEquals(1, complaintService.search(null, Status.SUBMITTED).size());
        assertEquals(0, complaintService.search(Category.ELECTRICITY_WATER, Status.IN_PROGRESS).size());
    }

    // ---- Complaint status changes -----------------------------------------

    @Test
    @DisplayName("Admin moves a complaint Submitted -> In Progress -> Resolved")
    void statusLifecycle() {
        Complaint c = complaintService.create(student.getId(), request("Leak", Category.ELECTRICITY_WATER));

        Complaint inProgress = complaintService.updateStatus(c.getId(), Status.IN_PROGRESS, "Plumber called");
        assertEquals(Status.IN_PROGRESS, inProgress.getStatus());
        assertEquals("Plumber called", inProgress.getAdminRemarks());

        Complaint resolved = complaintService.updateStatus(c.getId(), Status.RESOLVED, "Pipe replaced");
        assertEquals(Status.RESOLVED, resolved.getStatus());
        assertNotNull(resolved.getResolvedAt());
    }

    @Test
    @DisplayName("Invalid status change is reported as an invalid operation")
    void invalidStatusChange() {
        Complaint c = complaintService.create(student.getId(), request("Leak", Category.ELECTRICITY_WATER));
        complaintService.updateStatus(c.getId(), Status.RESOLVED, null);
        assertThrows(InvalidOperationException.class,
                () -> complaintService.updateStatus(c.getId(), Status.IN_PROGRESS, null));
    }

    @Test
    @DisplayName("Updating an unknown complaint fails")
    void updateUnknown() {
        assertThrows(ResourceNotFoundException.class,
                () -> complaintService.updateStatus(999_999L, Status.IN_PROGRESS, null));
    }

    // ---- Dashboard statistics ----------------------------------------------

    @Test
    @DisplayName("Dashboard stats count complaints per status")
    void stats() {
        Complaint a = complaintService.create(student.getId(), request("A", Category.CAMPUS_FACILITIES));
        Complaint b = complaintService.create(student.getId(), request("B", Category.CAMPUS_FACILITIES));
        complaintService.create(student.getId(), request("C", Category.CAMPUS_FACILITIES));
        complaintService.updateStatus(a.getId(), Status.IN_PROGRESS, null);
        complaintService.updateStatus(b.getId(), Status.RESOLVED, null);

        StatsResponse stats = complaintService.stats();

        assertEquals(3, stats.total());
        assertEquals(1, stats.submitted());
        assertEquals(1, stats.inProgress());
        assertEquals(1, stats.resolved());
    }
}
