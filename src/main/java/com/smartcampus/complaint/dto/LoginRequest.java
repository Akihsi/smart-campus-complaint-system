package com.smartcampus.complaint.dto;

import jakarta.validation.constraints.NotBlank;

/** "identifier" is the email for students and the username for admins. */
public record LoginRequest(
        @NotBlank(message = "Identifier is required") String identifier,
        @NotBlank(message = "Password is required") String password) {
}
