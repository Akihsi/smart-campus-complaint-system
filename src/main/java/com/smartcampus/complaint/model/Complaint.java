package com.smartcampus.complaint.model;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaints")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Category category;

    @Column(nullable = false, length = 150)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.SUBMITTED;

    @Enumerated(EnumType.STRING)
    @ColumnDefault("'MEDIUM'")
    @Column(nullable = false, length = 10)
    private Priority priority = Priority.MEDIUM;

    @Column(name = "admin_remarks", length = 1000)
    private String adminRemarks;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    protected Complaint() {
    }

    public Complaint(String title, String description, Category category, String location, Student student) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.student = student;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /** Moves the complaint to a new status, enforcing the lifecycle rules. */
    public void changeStatus(Status next, String remarks) {
        if (!status.canTransitionTo(next)) {
            throw new IllegalStateException(
                    "Cannot change status from " + status.getLabel() + " to " + (next == null ? "null" : next.getLabel()));
        }
        this.status = next;
        if (remarks != null && !remarks.isBlank()) {
            this.adminRemarks = remarks.trim();
        }
        if (next == Status.RESOLVED) {
            this.resolvedAt = LocalDateTime.now();
        }
    }

    public void changePriority(Priority next) {
        if (next != null) {
            this.priority = next;
        }
    }

    public Priority getPriority() { return priority; }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public String getLocation() { return location; }
    public Status getStatus() { return status; }
    public String getAdminRemarks() { return adminRemarks; }
    public Student getStudent() { return student; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
}
