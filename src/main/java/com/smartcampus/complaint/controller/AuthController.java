package com.smartcampus.complaint.controller;

import com.smartcampus.complaint.dto.LoginRequest;
import com.smartcampus.complaint.dto.LoginResponse;
import com.smartcampus.complaint.model.Admin;
import com.smartcampus.complaint.model.Student;
import com.smartcampus.complaint.security.AuthInterceptor;
import com.smartcampus.complaint.security.AuthService;
import com.smartcampus.complaint.service.AdminService;
import com.smartcampus.complaint.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final StudentService studentService;
    private final AdminService adminService;
    private final AuthService authService;

    public AuthController(StudentService studentService, AdminService adminService, AuthService authService) {
        this.studentService = studentService;
        this.adminService = adminService;
        this.authService = authService;
    }

    @PostMapping("/student/login")
    public LoginResponse studentLogin(@Valid @RequestBody LoginRequest req) {
        Student s = studentService.authenticate(req.identifier(), req.password());
        AuthService.Session session = authService.login(AuthService.Role.STUDENT, s.getId(), s.getName());
        return toResponse(session);
    }

    @PostMapping("/admin/login")
    public LoginResponse adminLogin(@Valid @RequestBody LoginRequest req) {
        Admin a = adminService.authenticate(req.identifier(), req.password());
        AuthService.Session session = authService.login(AuthService.Role.ADMIN, a.getId(), a.getUsername());
        return toResponse(session);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        authService.logout(AuthInterceptor.extractToken(request));
    }

    private LoginResponse toResponse(AuthService.Session s) {
        return new LoginResponse(s.token(), s.role().name(), s.userId(), s.displayName());
    }
}
