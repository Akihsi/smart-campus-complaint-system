package com.smartcampus.complaint.security;

import com.smartcampus.complaint.exception.AccessDeniedException;
import com.smartcampus.complaint.exception.AuthenticationFailedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protects /api/**. Paths under /api/admin need the ADMIN role; everything else
 * needs STUDENT. Exceptions are rendered by GlobalExceptionHandler.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_ATTRIBUTE = "authSession";

    private final AuthService authService;

    public AuthInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        AuthService.Session session = authService.validate(extractToken(request));

        boolean adminPath = request.getRequestURI().startsWith("/api/admin");
        AuthService.Role required = adminPath ? AuthService.Role.ADMIN : AuthService.Role.STUDENT;
        if (session.role() != required) {
            throw new AccessDeniedException("You do not have permission to access this resource");
        }
        request.setAttribute(SESSION_ATTRIBUTE, session);
        return true;
    }

    public static String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        return header.substring(7).trim();
    }

    /** Helper used by controllers. */
    public static AuthService.Session session(HttpServletRequest request) {
        Object s = request.getAttribute(SESSION_ATTRIBUTE);
        if (s == null) {
            throw new AuthenticationFailedException("Please log in to continue");
        }
        return (AuthService.Session) s;
    }
}
