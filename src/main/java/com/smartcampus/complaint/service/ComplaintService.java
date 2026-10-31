package com.smartcampus.complaint.service;

import com.smartcampus.complaint.dto.ComplaintRequest;
import com.smartcampus.complaint.dto.StatsResponse;
import com.smartcampus.complaint.exception.InvalidOperationException;
import com.smartcampus.complaint.exception.ResourceNotFoundException;
import com.smartcampus.complaint.model.Category;
import com.smartcampus.complaint.model.Complaint;
import com.smartcampus.complaint.model.Status;
import com.smartcampus.complaint.model.Student;
import com.smartcampus.complaint.repository.ComplaintRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ComplaintService {

    private final ComplaintRepository complaints;
    private final StudentService students;

    public ComplaintService(ComplaintRepository complaints, StudentService students) {
        this.complaints = complaints;
        this.students = students;
    }

    /** Student: submit a complaint. It always starts as SUBMITTED. */
    public Complaint create(Long studentId, ComplaintRequest req) {
        validate(req);
        Student student = students.getById(studentId);
        Complaint complaint = new Complaint(
                req.title().trim(), req.description().trim(), req.category(), req.location().trim(), student);
        return complaints.save(complaint);
    }

    /** Student: complaint history (newest first). */
    @Transactional(readOnly = true)
    public List<Complaint> findByStudent(Long studentId) {
        return complaints.findByStudentId(studentId);
    }

    /** Student: view one of their own complaints. Someone else's complaint looks like "not found". */
    @Transactional(readOnly = true)
    public Complaint findForStudent(Long complaintId, Long studentId) {
        Complaint complaint = getById(complaintId);
        if (!complaint.getStudent().getId().equals(studentId)) {
            throw new ResourceNotFoundException("Complaint not found: " + complaintId);
        }
        return complaint;
    }

    /** Admin: all complaints, optionally filtered by category and/or status. */
    @Transactional(readOnly = true)
    public List<Complaint> search(Category category, Status status) {
        return complaints.search(category, status);
    }

    @Transactional(readOnly = true)
    public Complaint getById(Long id) {
        return complaints.findWithStudentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + id));
    }

    /** Admin: move a complaint forward (Submitted -> In Progress -> Resolved). */
    public Complaint updateStatus(Long id, Status newStatus, String remarks) {
        Complaint complaint = getById(id);
        try {
            complaint.changeStatus(newStatus, remarks);
        } catch (IllegalStateException ex) {
            throw new InvalidOperationException(ex.getMessage());
        }
        return complaints.save(complaint);
    }

    /** Admin: dashboard numbers. */
    @Transactional(readOnly = true)
    public StatsResponse stats() {
        long submitted = complaints.countByStatus(Status.SUBMITTED);
        long inProgress = complaints.countByStatus(Status.IN_PROGRESS);
        long resolved = complaints.countByStatus(Status.RESOLVED);
        return new StatsResponse(submitted + inProgress + resolved, submitted, inProgress, resolved);
    }

    private void validate(ComplaintRequest req) {
        if (req == null) {
            throw new InvalidOperationException("Complaint details are required");
        }
        if (isBlank(req.title())) {
            throw new InvalidOperationException("Title is required");
        }
        if (isBlank(req.description()) || req.description().trim().length() < 10) {
            throw new InvalidOperationException("Description must be at least 10 characters");
        }
        if (req.category() == null) {
            throw new InvalidOperationException("Category is required");
        }
        if (isBlank(req.location())) {
            throw new InvalidOperationException("Location is required");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
