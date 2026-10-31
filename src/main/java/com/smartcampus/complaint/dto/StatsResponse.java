package com.smartcampus.complaint.dto;

/** Dashboard metrics: Total, Submitted, In Progress, Resolved. */
public record StatsResponse(long total, long submitted, long inProgress, long resolved) {
}
