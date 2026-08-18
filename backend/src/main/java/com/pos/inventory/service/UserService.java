package com.pos.inventory.service;

import com.pos.inventory.model.User;
import com.pos.inventory.repository.RoleRepository;
import com.pos.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User createUser(User user, String rawPassword, String roleName) {
        // 3. KRITIS: Wajib melakukan hash terhadap password sebelum menyimpannya ke database
        user.setPassword(passwordEncoder.encode(rawPassword));
        
        roleRepository.findByName(roleName).ifPresent(role -> {
            user.getRoles().add(role);
        });
        
        return userRepository.save(user);
    }

    @Transactional
    public void resetPassword(Long userId, String newRawPassword) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
        
        // 3. KRITIS: Hash ulang saat admin melakukan reset password
        user.setPassword(passwordEncoder.encode(newRawPassword));
        userRepository.save(user);
    }

    @Transactional
    public void toggleUserStatus(Long userId, boolean enabled) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
        user.setEnabled(enabled); // Mengunci (blokir) atau mengaktifkan akun
        userRepository.save(user);
    }
    
    @Transactional
    public void updateUserName(Long userId, String newName) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
        user.setName(newName);
        userRepository.save(user);
    }
}
