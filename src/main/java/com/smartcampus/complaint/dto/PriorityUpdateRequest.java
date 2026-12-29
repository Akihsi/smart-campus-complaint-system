package com.smartcampus.complaint.dto;

import com.smartcampus.complaint.model.Priority;
import jakarta.validation.constraints.NotNull;

public record PriorityUpdateRequest(@NotNull(message = "Priority is required") Priority priority) {
}
