package com.smartcampus.complaint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Name is required") @Size(max = 100) String name,
        @NotBlank(message = "Roll number is required") @Size(max = 30) String rollNumber,
        @NotBlank(message = "Email is required") @Email(message = "Email is not valid") @Size(max = 150) String email,
        @NotBlank(message = "Password is required") @Size(min = 6, max = 72, message = "Password must be 6-72 characters") String password) {
}
