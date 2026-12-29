package com.smartcampus.complaint.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

/** One entry in a complaint's timeline. */
@Entity
@Table(name = "status_history")
public class StatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Complaint complaint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(length = 1000)
    private String remarks;

    @Column(name = "changed_at", nullable = false, updatable = false)
    private LocalDateTime changedAt;

    protected StatusHistory() {
    }

    public StatusHistory(Complaint complaint, Status status, String remarks) {
        this.complaint = complaint;
        this.status = status;
        this.remarks = remarks == null || remarks.isBlank() ? null : remarks.trim();
    }

    @PrePersist
    void onCreate() {
        this.changedAt = LocalDateTime.now();
    }

    public Status getStatus() { return status; }
    public String getRemarks() { return remarks; }
    public LocalDateTime getChangedAt() { return changedAt; }
}
