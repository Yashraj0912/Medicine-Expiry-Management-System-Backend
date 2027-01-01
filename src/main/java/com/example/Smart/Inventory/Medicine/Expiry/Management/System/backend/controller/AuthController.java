package com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.controller;

import com.example.Smart.Inventory.Medicine.Expiry.Management.System.backend.security.JwtService;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.Admin;
import com.example.Smart.Inventory.Medicine.Expiry.Management.System.database.repository.AdminRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    public record LoginRequest(String username, String password) {}

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(AdminRepository adminRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req) {
        String username = req.username() == null ? "" : req.username().trim();
        Admin admin = adminRepository.findByUsername(username).orElse(null);

        if (admin == null || req.password() == null
                || !passwordEncoder.matches(req.password(), admin.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password"));
        }

        return ResponseEntity.ok(Map.of(
                "token", jwtService.generate(admin),
                "type", "Bearer",
                "expiresIn", jwtService.expirySeconds(),
                "username", admin.getUsername(),
                "role", admin.getRole()));
    }

    // GET /api/auth/me  (needs a valid token)
    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("username", jwt.getSubject(), "role", jwt.getClaimAsString("role"));
    }
}