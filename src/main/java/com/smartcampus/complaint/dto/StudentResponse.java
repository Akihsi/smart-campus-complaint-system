package com.smartcampus.complaint.dto;

import com.smartcampus.complaint.model.Student;

public record StudentResponse(Long id, String name, String rollNumber, String email) {

    public static StudentResponse from(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getRollNumber(), s.getEmail());
    }
}
