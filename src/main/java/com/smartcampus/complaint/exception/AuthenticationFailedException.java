package com.smartcampus.complaint.exception;

/** Thrown for bad credentials, missing/expired tokens (HTTP 401). */
public class AuthenticationFailedException extends RuntimeException {
    public AuthenticationFailedException(String message) {
        super(message);
    }
}
