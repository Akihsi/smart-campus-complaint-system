package com.smartcampus.complaint.service;

import com.smartcampus.complaint.dto.RegisterRequest;
import com.smartcampus.complaint.exception.AuthenticationFailedException;
import com.smartcampus.complaint.exception.DuplicateResourceException;
import com.smartcampus.complaint.exception.ResourceNotFoundException;
import com.smartcampus.complaint.model.Student;
import com.smartcampus.complaint.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    private final StudentRepository students;
    private final PasswordEncoder encoder;

    public StudentService(StudentRepository students, PasswordEncoder encoder) {
        this.students = students;
        this.encoder = encoder;
    }

    public Student register(RegisterRequest req) {
        String email = req.email().trim();
        String roll = req.rollNumber().trim();

        if (students.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A student with this email is already registered");
        }
        if (students.existsByRollNumberIgnoreCase(roll)) {
            throw new DuplicateResourceException("A student with this roll number is already registered");
        }
        Student student = new Student(req.name().trim(), roll, email, encoder.encode(req.password()));
        return students.save(student);
    }

    @Transactional(readOnly = true)
    public Student authenticate(String email, String password) {
        Student student = students.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new AuthenticationFailedException("Invalid email or password"));
        if (!encoder.matches(password, student.getPasswordHash())) {
            throw new AuthenticationFailedException("Invalid email or password");
        }
        return student;
    }

    @Transactional(readOnly = true)
    public Student getById(Long id) {
        return students.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }
}
