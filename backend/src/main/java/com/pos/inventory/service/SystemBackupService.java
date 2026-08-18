package com.pos.inventory.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class SystemBackupService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final String uploadsDir = "./uploads/";

    public byte[] generateSystemBackupZip() throws IOException {
        Path tempDir = Files.createTempDirectory("pos_backup_");
        Path dumpFilePath = tempDir.resolve("database_backup.sql");

        try {
            // 1. Export H2 database to SQL script
            // Gunakan path dengan forward slash agar tidak ada masalah escaping di H2
            String sqlPath = dumpFilePath.toAbsolutePath().toString().replace("\\", "/");
            jdbcTemplate.execute("SCRIPT TO '" + sqlPath + "'");

            // 2. Zip the .sql file and the ./uploads/ directory ke dalam in-memory ByteArrayOutputStream
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ZipOutputStream zos = new ZipOutputStream(baos)) {
                
                // Tambahkan Database Dump ke Root dari Zip
                if (Files.exists(dumpFilePath)) {
                    ZipEntry dumpEntry = new ZipEntry("database_backup.sql");
                    zos.putNextEntry(dumpEntry);
                    Files.copy(dumpFilePath, zos);
                    zos.closeEntry();
                }

                // Tambahkan semua file dari folder Uploads ke folder 'uploads/' di Zip
                Path uploadsPath = Paths.get(uploadsDir);
                if (Files.exists(uploadsPath) && Files.isDirectory(uploadsPath)) {
                    Files.walkFileTree(uploadsPath, new SimpleFileVisitor<Path>() {
                        @Override
                        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                            String zipEntryName = "uploads/" + uploadsPath.relativize(file).toString().replace("\\", "/");
                            ZipEntry zipEntry = new ZipEntry(zipEntryName);
                            zos.putNextEntry(zipEntry);
                            Files.copy(file, zos);
                            zos.closeEntry();
                            return FileVisitResult.CONTINUE;
                        }
                    });
                }
            }

            return baos.toByteArray();
        } finally {
            // 3. Bersihkan file temporary
            Files.deleteIfExists(dumpFilePath);
            Files.deleteIfExists(tempDir);
        }
    }
}
