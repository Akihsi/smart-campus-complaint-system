package com.smartcampus.complaint.service;

import com.smartcampus.complaint.dto.RegisterRequest;
import com.smartcampus.complaint.exception.AuthenticationFailedException;
import com.smartcampus.complaint.exception.DuplicateResourceException;
import com.smartcampus.complaint.exception.ResourceNotFoundException;
import com.smartcampus.complaint.model.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class StudentServiceTest {

    @Autowired
    private StudentService studentService;

    private RegisterRequest request(String roll, String email) {
        return new RegisterRequest("Asha Verma", roll, email, "secret123");
    }

    @Test
    @DisplayName("Registering a student saves them with a hashed password")
    void registerStudent() {
        Student s = studentService.register(request("2K23001", "asha@example.com"));

        assertNotNull(s.getId());
        assertEquals("asha@example.com", s.getEmail());
        assertNotEquals("secret123", s.getPasswordHash());
    }

    @Test
    @DisplayName("Duplicate email is rejected (case-insensitive)")
    void duplicateEmail() {
        studentService.register(request("2K23001", "asha@example.com"));
        assertThrows(DuplicateResourceException.class,
                () -> studentService.register(request("2K23002", "ASHA@example.com")));
    }

    @Test
    @DisplayName("Duplicate roll number is rejected")
    void duplicateRollNumber() {
        studentService.register(request("2K23001", "asha@example.com"));
        assertThrows(DuplicateResourceException.class,
                () -> studentService.register(request("2k23001", "other@example.com")));
    }

    @Test
    @DisplayName("Login succeeds with the right password")
    void authenticateSuccess() {
        Student registered = studentService.register(request("2K23001", "asha@example.com"));
        Student loggedIn = studentService.authenticate("asha@example.com", "secret123");
        assertEquals(registered.getId(), loggedIn.getId());
    }

    @Test
    @DisplayName("Login fails with a wrong password or unknown email")
    void authenticateFailure() {
        studentService.register(request("2K23001", "asha@example.com"));
        assertThrows(AuthenticationFailedException.class,
                () -> studentService.authenticate("asha@example.com", "wrong-pass"));
        assertThrows(AuthenticationFailedException.class,
                () -> studentService.authenticate("nobody@example.com", "secret123"));
    }

    @Test
    @DisplayName("Looking up a missing student fails")
    void getByIdMissing() {
        assertThrows(ResourceNotFoundException.class, () -> studentService.getById(999_999L));
    }
}
