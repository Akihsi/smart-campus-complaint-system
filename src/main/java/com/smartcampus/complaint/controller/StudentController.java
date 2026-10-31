package com.smartcampus.complaint.controller;

import com.smartcampus.complaint.dto.RegisterRequest;
import com.smartcampus.complaint.dto.StudentResponse;
import com.smartcampus.complaint.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse register(@Valid @RequestBody RegisterRequest req) {
        return StudentResponse.from(studentService.register(req));
    }
}
