package com.smartcampus.complaint.model;

/** Complaint categories taken from the project's problem statement. */
public enum Category {
    CLASSROOM_INFRASTRUCTURE("Classroom infrastructure"),
    ELECTRICITY_WATER("Electricity and water"),
    CLEANLINESS_MAINTENANCE("Cleanliness and maintenance"),
    WIFI_CONNECTIVITY("Wi-Fi and connectivity"),
    CAMPUS_FACILITIES("Campus facilities");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
