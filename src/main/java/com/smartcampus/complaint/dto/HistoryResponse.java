package com.smartcampus.complaint.dto;

import com.smartcampus.complaint.model.StatusHistory;

import java.time.LocalDateTime;

public record HistoryResponse(String status, String statusLabel, String remarks, LocalDateTime changedAt) {

    public static HistoryResponse from(StatusHistory h) {
        return new HistoryResponse(h.getStatus().name(), h.getStatus().getLabel(), h.getRemarks(), h.getChangedAt());
    }
}
