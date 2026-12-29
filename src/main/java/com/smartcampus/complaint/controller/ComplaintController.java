package com.smartcampus.complaint.controller;

import com.smartcampus.complaint.dto.ComplaintRequest;
import com.smartcampus.complaint.dto.ComplaintResponse;
import com.smartcampus.complaint.dto.HistoryResponse;
import com.smartcampus.complaint.security.AuthInterceptor;
import com.smartcampus.complaint.service.ComplaintService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Student-facing complaint endpoints. A student only ever sees their own complaints. */
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComplaintResponse submit(@Valid @RequestBody ComplaintRequest req, HttpServletRequest request) {
        Long studentId = AuthInterceptor.session(request).userId();
        return ComplaintResponse.from(complaintService.create(studentId, req));
    }

    @GetMapping("/mine")
    public List<ComplaintResponse> mine(HttpServletRequest request) {
        Long studentId = AuthInterceptor.session(request).userId();
        return complaintService.findByStudent(studentId).stream().map(ComplaintResponse::from).toList();
    }

    @GetMapping("/{id}/history")
    public List<HistoryResponse> history(@PathVariable Long id, HttpServletRequest request) {
        Long studentId = AuthInterceptor.session(request).userId();
        complaintService.findForStudent(id, studentId);
        return complaintService.timeline(id).stream().map(HistoryResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ComplaintResponse get(@PathVariable Long id, HttpServletRequest request) {
        Long studentId = AuthInterceptor.session(request).userId();
        return ComplaintResponse.from(complaintService.findForStudent(id, studentId));
    }
}
