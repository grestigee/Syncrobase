package com.pos.inventory.controller;

import com.pos.inventory.service.AuthService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import com.pos.inventory.model.User;
import com.pos.inventory.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        try {
            // AuthService returns the JWT token string on success
            String token = authService.login(loginRequest.getUsername(), loginRequest.getPassword(), request);
            
            // The frontend Vue component expects an object with { token: "...", role: "..." }
            // For now, assuming anyone logging in is an ADMIN, but in a real app this should be fetched from the User entity
            Map<String, String> response = new HashMap<>();
            response.put("token", token);
            response.put("role", "ROLE_SUPER_ADMIN");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(401).body(errorResponse);
        }
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/update-account")
    public ResponseEntity<?> updateAccount(@RequestBody Map<String, String> updateRequest) {
        try {
            String newUsername = updateRequest.get("username");
            String newPassword = updateRequest.get("password");

            // Karena saat ini sistem hanya memiliki 1 admin utama, kita ambil user pertama
            List<User> users = userRepository.findAll();
            if (users.isEmpty()) {
                throw new RuntimeException("Tidak ada user dalam database.");
            }
            
            User admin = users.get(0);
            
            if (newUsername != null && !newUsername.trim().isEmpty()) {
                admin.setUsername(newUsername);
            }
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                admin.setPassword(passwordEncoder.encode(newPassword));
            }
            
            userRepository.save(admin);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Akun berhasil diperbarui.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}

@Data
class LoginRequest {
    private String username;
    private String password;
}
