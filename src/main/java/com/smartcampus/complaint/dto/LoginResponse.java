package com.smartcampus.complaint.dto;

public record LoginResponse(String token, String role, Long userId, String displayName) {
}
