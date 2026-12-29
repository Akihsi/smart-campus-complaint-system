package com.smartcampus.complaint.service;

import com.smartcampus.complaint.dto.ComplaintRequest;
import com.smartcampus.complaint.dto.StatsResponse;
import com.smartcampus.complaint.exception.InvalidOperationException;
import com.smartcampus.complaint.exception.ResourceNotFoundException;
import com.smartcampus.complaint.model.Category;
import com.smartcampus.complaint.model.Complaint;
import com.smartcampus.complaint.model.Priority;
import com.smartcampus.complaint.model.StatusHistory;
import com.smartcampus.complaint.model.Status;
import com.smartcampus.complaint.model.Student;
import com.smartcampus.complaint.repository.ComplaintRepository;
import com.smartcampus.complaint.repository.StatusHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ComplaintService {

    private final ComplaintRepository complaints;
    private final StudentService students;

    private final StatusHistoryRepository history;

    public ComplaintService(ComplaintRepository complaints, StudentService students,
                            StatusHistoryRepository history) {
        this.history = history;
        this.complaints = complaints;
        this.students = students;
    }

    /** Student: submit a complaint. It always starts as SUBMITTED. */
    public Complaint create(Long studentId, ComplaintRequest req) {
        validate(req);
        Student student = students.getById(studentId);
        Complaint complaint = new Complaint(
                req.title().trim(), req.description().trim(), req.category(), req.location().trim(), student);
        complaint.changePriority(req.priority());
        Complaint saved = complaints.save(complaint);
        history.save(new StatusHistory(saved, Status.SUBMITTED, null));
        return saved;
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
        return search(category, status, null, null);
    }

    /**
     * Admin: filter, keyword search and sort.
     * sort is "newest" (default), "oldest" or "priority" (most urgent first).
     */
    @Transactional(readOnly = true)
    public List<Complaint> search(Category category, Status status, String keyword, String sort) {
        String term = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String escaped = term.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        List<Complaint> found = complaints.search(category, status, "%" + escaped + "%");

        // The query returns newest first.
        if ("oldest".equals(sort)) {
            return found.stream()
                    .sorted(Comparator.comparing(Complaint::getCreatedAt).thenComparing(Complaint::getId))
                    .toList();
        }
        if ("priority".equals(sort)) {
            return found.stream()
                    .sorted(Comparator.comparing(Complaint::getPriority, Comparator.reverseOrder()))
                    .toList();
        }
        return found;
    }

    /** Admin: change how urgent an open complaint is. */
    public Complaint updatePriority(Long id, Priority priority) {
        Complaint complaint = getById(id);
        if (complaint.getStatus() == Status.RESOLVED) {
            throw new InvalidOperationException("A resolved complaint cannot be changed");
        }
        complaint.changePriority(priority);
        return complaints.save(complaint);
    }

    /** Timeline, oldest first. Callers must check access to the complaint first. */
    @Transactional(readOnly = true)
    public List<StatusHistory> timeline(Long complaintId) {
        return history.findTimeline(complaintId);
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
        history.save(new StatusHistory(complaint, newStatus, remarks));
        return complaints.save(complaint);
    }

    /** Admin: dashboard numbers. */
    @Transactional(readOnly = true)
    public StatsResponse stats() {
        long submitted = complaints.countByStatus(Status.SUBMITTED);
        long inProgress = complaints.countByStatus(Status.IN_PROGRESS);
        long resolved = complaints.countByStatus(Status.RESOLVED);
        List<StatsResponse.Count> byCategory = Arrays.stream(Category.values())
                .map(c -> new StatsResponse.Count(c.name(), c.getLabel(), complaints.countByCategory(c)))
                .toList();
        List<StatsResponse.Count> byPriority = Arrays.stream(Priority.values())
                .map(p -> new StatsResponse.Count(p.name(), p.getLabel(), complaints.countByPriority(p)))
                .toList();
        return new StatsResponse(submitted + inProgress + resolved, submitted, inProgress, resolved,
                byCategory, byPriority);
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
