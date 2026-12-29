package com.smartcampus.complaint.dto;

import java.util.List;

/** Dashboard metrics: status totals plus the data for the charts. */
public record StatsResponse(long total, long submitted, long inProgress, long resolved,
                            List<Count> byCategory, List<Count> byPriority) {

    public record Count(String value, String label, long count) {
    }
}
