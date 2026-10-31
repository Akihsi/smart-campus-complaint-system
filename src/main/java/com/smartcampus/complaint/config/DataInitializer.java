package com.smartcampus.complaint.config;

import com.smartcampus.complaint.service.AdminService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Creates the default administrator account on first start. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AdminService adminService;
    private final String username;
    private final String password;

    public DataInitializer(AdminService adminService,
                           @Value("${app.admin.username}") String username,
                           @Value("${app.admin.password}") String password) {
        this.adminService = adminService;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        adminService.createIfMissing(username, password);
    }
}
