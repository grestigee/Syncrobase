package com.pos.inventory.service;

import com.pos.inventory.model.LoginHistory;
import com.pos.inventory.model.User;
import com.pos.inventory.repository.LoginHistoryRepository;
import com.pos.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private LoginHistoryRepository loginHistoryRepository;

    // Service autentikasi untuk memverifikasi kredensial
    public String login(String username, String rawPassword, HttpServletRequest request) {
        String ipAddress = request.getRemoteAddr();
        String userAgent = request.getHeader("User-Agent");
        
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        boolean isSuccess = false;
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Memverifikasi password menggunakan encoder (jangan pernah membandingkan plaintext)
            if (passwordEncoder.matches(rawPassword, user.getPassword()) && user.getEnabled()) {
                isSuccess = true;
            }
        }
        
        // 2. KRITIS: Wajib merekam log masuk setiap kali ada percobaan, terlepas berhasil atau gagal
        logAttempt(username, ipAddress, userAgent, isSuccess ? "SUCCESS" : "FAILED");
        
        if (!isSuccess) {
            throw new RuntimeException("Kredensial tidak valid atau akun telah diblokir.");
        }
        
        // Di aplikasi nyata, Anda akan menghasilkan dan mengembalikan token JWT di sini
        return "jwt-token-disini";
    }
    
    private void logAttempt(String username, String ip, String agent, String status) {
        LoginHistory history = new LoginHistory();
        history.setUsername(username);
        history.setIpAddress(ip != null ? ip : "Unknown");
        history.setUserAgent(agent != null ? agent : "Unknown");
        history.setStatus(status);
        history.setLoginTime(LocalDateTime.now());
        loginHistoryRepository.save(history);
    }
}
