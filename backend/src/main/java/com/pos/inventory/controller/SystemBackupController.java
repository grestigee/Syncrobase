package com.pos.inventory.controller;

import com.pos.inventory.service.SystemBackupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/system/backup")
public class SystemBackupController {

    @Autowired
    private SystemBackupService systemBackupService;

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadBackup() {
        try {
            // Triggers the backup generation in memory
            byte[] zipData = systemBackupService.generateSystemBackupZip();

            // Format YYYYMMDD
            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String filename = "POS_Backup_" + dateStr + ".zip";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("application/zip"))
                    .body(zipData);
        } catch (Exception e) {
            // For production, you should log the error deeply and return a structured JSON response for the frontend
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(null);
        }
    }
}
