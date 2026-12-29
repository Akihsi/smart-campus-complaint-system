package com.smartcampus.complaint.dto;

import com.smartcampus.complaint.model.Category;
import com.smartcampus.complaint.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComplaintRequest(
        @NotBlank(message = "Title is required") @Size(max = 120, message = "Title must be at most 120 characters") String title,
        @NotBlank(message = "Description is required") @Size(min = 10, max = 2000, message = "Description must be 10-2000 characters") String description,
        @NotNull(message = "Category is required") Category category,
        @NotBlank(message = "Location is required") @Size(max = 150, message = "Location must be at most 150 characters") String location,
        Priority priority) {

    /** Priority is optional and defaults to Medium. */
    public ComplaintRequest(String title, String description, Category category, String location) {
        this(title, description, category, location, null);
    }
}
