package com.smartcampus.complaint.dto;

import com.smartcampus.complaint.model.Status;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusUpdateRequest(
        @NotNull(message = "Status is required") Status status,
        @Size(max = 1000, message = "Remarks must be at most 1000 characters") String remarks) {
}
