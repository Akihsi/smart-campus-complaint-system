package com.smartcampus.complaint.controller;

import com.smartcampus.complaint.model.Category;
import com.smartcampus.complaint.model.Status;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Public lookup lists so the frontend never hard-codes categories or statuses. */
@RestController
@RequestMapping("/api/meta")
public class MetaController {

    @GetMapping("/categories")
    public List<Map<String, String>> categories() {
        return Arrays.stream(Category.values())
                .map(c -> Map.of("value", c.name(), "label", c.getLabel()))
                .toList();
    }

    @GetMapping("/statuses")
    public List<Map<String, String>> statuses() {
        return Arrays.stream(Status.values())
                .map(s -> Map.of("value", s.name(), "label", s.getLabel()))
                .toList();
    }
}
