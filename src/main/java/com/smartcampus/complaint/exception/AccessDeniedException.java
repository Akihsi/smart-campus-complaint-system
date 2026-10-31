package com.smartcampus.complaint.exception;

/** Thrown when a logged-in user lacks the role for an endpoint (HTTP 403). */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
