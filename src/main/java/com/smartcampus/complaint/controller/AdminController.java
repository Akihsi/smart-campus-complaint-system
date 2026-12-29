package com.smartcampus.complaint.controller;

import com.smartcampus.complaint.dto.ComplaintResponse;
import com.smartcampus.complaint.dto.HistoryResponse;
import com.smartcampus.complaint.dto.PriorityUpdateRequest;
import com.smartcampus.complaint.dto.StatsResponse;
import com.smartcampus.complaint.dto.StatusUpdateRequest;
import com.smartcampus.complaint.model.Category;
import com.smartcampus.complaint.model.Status;
import com.smartcampus.complaint.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin dashboard endpoints (role ADMIN enforced by AuthInterceptor). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ComplaintService complaintService;

    public AdminController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping("/complaints")
    public List<ComplaintResponse> list(@RequestParam(required = false) Category category,
                                        @RequestParam(required = false) Status status,
                                        @RequestParam(required = false) String q,
                                        @RequestParam(required = false) String sort) {
        return complaintService.search(category, status, q, sort).stream().map(ComplaintResponse::from).toList();
    }

    @GetMapping("/complaints/{id}")
    public ComplaintResponse get(@PathVariable Long id) {
        return ComplaintResponse.from(complaintService.getById(id));
    }

    @PatchMapping("/complaints/{id}/status")
    public ComplaintResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest req) {
        return ComplaintResponse.from(complaintService.updateStatus(id, req.status(), req.remarks()));
    }

    @PatchMapping("/complaints/{id}/priority")
    public ComplaintResponse updatePriority(@PathVariable Long id, @Valid @RequestBody PriorityUpdateRequest req) {
        return ComplaintResponse.from(complaintService.updatePriority(id, req.priority()));
    }

    @GetMapping("/complaints/{id}/history")
    public List<HistoryResponse> history(@PathVariable Long id) {
        complaintService.getById(id);
        return complaintService.timeline(id).stream().map(HistoryResponse::from).toList();
    }

    @GetMapping("/stats")
    public StatsResponse stats() {
        return complaintService.stats();
    }
}
