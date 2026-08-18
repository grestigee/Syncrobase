package com.pos.inventory.controller;

import com.pos.inventory.model.User;
import com.pos.inventory.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
// 1. KRITIS: Hanya pengguna dengan Role SUPER_ADMIN yang bisa mengakses semua endpoint ini
@PreAuthorize("hasRole('SUPER_ADMIN')") 
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserCreationRequest req) {
        User user = new User();
        user.setUsername(req.getUsername());
        user.setName(req.getName());
        user.setEnabled(req.getEnabled());
        
        User created = userService.createUser(user, req.getPassword(), req.getRole());
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable Long id, @RequestBody PasswordResetRequest req) {
        userService.resetPassword(id, req.getNewPassword());
        return ResponseEntity.ok().body("Password berhasil direset");
    }

    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id, @RequestParam boolean enabled) {
        userService.toggleUserStatus(id, enabled);
        return ResponseEntity.ok().body(enabled ? "Akun diaktifkan" : "Akun dinonaktifkan/diblokir");
    }
}

@Data
class UserCreationRequest {
    private String username;
    private String name;
    private String password;
    private String role;
    private Boolean enabled = true;
}

@Data
class PasswordResetRequest {
    private String newPassword;
}
