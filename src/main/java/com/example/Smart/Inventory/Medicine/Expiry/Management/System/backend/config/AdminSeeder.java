package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.config;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.Admin;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final AdminRepository repo;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public AdminSeeder(AdminRepository repo, PasswordEncoder encoder,
                       @Value("${app.admin.username}") String username,
                       @Value("${app.admin.password}") String password) {
        this.repo = repo;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            Admin admin = new Admin();
            admin.setUsername(username);
            admin.setPasswordHash(encoder.encode(password));
            repo.save(admin);
        }
    }
}