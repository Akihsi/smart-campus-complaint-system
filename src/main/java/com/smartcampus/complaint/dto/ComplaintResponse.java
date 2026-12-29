package com.smartcampus.complaint.dto;

import com.smartcampus.complaint.model.Complaint;

import java.time.LocalDateTime;

public record ComplaintResponse(
        Long id,
        String title,
        String description,
        String category,
        String categoryLabel,
        String location,
        String status,
        String statusLabel,
        String priority,
        String priorityLabel,
        String adminRemarks,
        String studentName,
        String studentRollNumber,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime resolvedAt) {

    public static ComplaintResponse from(Complaint c) {
        return new ComplaintResponse(
                c.getId(), c.getTitle(), c.getDescription(),
                c.getCategory().name(), c.getCategory().getLabel(),
                c.getLocation(),
                c.getStatus().name(), c.getStatus().getLabel(),
                c.getPriority().name(), c.getPriority().getLabel(),
                c.getAdminRemarks(),
                c.getStudent().getName(), c.getStudent().getRollNumber(),
                c.getCreatedAt(), c.getUpdatedAt(), c.getResolvedAt());
    }
}
