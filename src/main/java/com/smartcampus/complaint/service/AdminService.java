package com.smartcampus.complaint.service;

import com.smartcampus.complaint.exception.AuthenticationFailedException;
import com.smartcampus.complaint.model.Admin;
import com.smartcampus.complaint.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final AdminRepository admins;
    private final PasswordEncoder encoder;

    public AdminService(AdminRepository admins, PasswordEncoder encoder) {
        this.admins = admins;
        this.encoder = encoder;
    }

    public Admin authenticate(String username, String password) {
        Admin admin = admins.findByUsername(username.trim())
                .orElseThrow(() -> new AuthenticationFailedException("Invalid username or password"));
        if (!encoder.matches(password, admin.getPasswordHash())) {
            throw new AuthenticationFailedException("Invalid username or password");
        }
        return admin;
    }

    @Transactional
    public Admin createIfMissing(String username, String rawPassword) {
        return admins.findByUsername(username)
                .orElseGet(() -> admins.save(new Admin(username, encoder.encode(rawPassword))));
    }
}
