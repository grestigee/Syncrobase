package com.pos.inventory.config;

import com.pos.inventory.model.Role;
import com.pos.inventory.model.User;
import com.pos.inventory.repository.RoleRepository;
import com.pos.inventory.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // 1. Constructor-based dependency injection
    public DatabaseSeeder(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 2. Seed Roles (Idempotent check)
        Role superAdminRole = createRoleIfNotFound("ROLE_SUPER_ADMIN");
        createRoleIfNotFound("ROLE_EXTERNAL_SUPPLIER");

        // 3. Seed Default Admin User (Idempotent check)
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            // Must be hashed before saving
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setName("System Administrator");
            admin.setEnabled(true);
            admin.getRoles().add(superAdminRole);
            
            userRepository.save(admin);
            System.out.println("Default Super Admin user seeded successfully.");
        }
    }

    // Helper method to ensure idempotency when creating roles
    private Role createRoleIfNotFound(String name) {
        return roleRepository.findByName(name).orElseGet(() -> {
            Role newRole = new Role();
            newRole.setName(name);
            return roleRepository.save(newRole);
        });
    }
}
