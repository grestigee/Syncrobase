package com.pos.inventory.controller;

import com.pos.inventory.model.LoginHistory;
import com.pos.inventory.service.LoginHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/login-logs")
// Hanya Super Admin yang berhak melihat log audit masuk
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class LoginHistoryController {

    @Autowired
    private LoginHistoryService loginHistoryService;

    // Endpoint kini menggunakan Server-Side Pagination
    @GetMapping
    public Page<LoginHistory> getLoginHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
            
        return loginHistoryService.getPaginatedLoginLogs(page, size);
    }
}
