package com.pos.inventory.service;

import com.pos.inventory.model.LoginHistory;
import com.pos.inventory.repository.LoginHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class LoginHistoryService {

    @Autowired
    private LoginHistoryRepository loginHistoryRepository;

    /**
     * Mengambil riwayat log masuk secara paginasi dari database.
     * 
     * @param page Nomor halaman (dimulai dari 0)
     * @param size Jumlah data per halaman
     * @return Page<LoginHistory> Objek Paginasi bawaan Spring Data JPA
     */
    public Page<LoginHistory> getPaginatedLoginLogs(int page, int size) {
        // Membuat request paginasi dengan pengurutan Descending berdasarkan waktu login (terbaru di atas)
        Pageable pageable = PageRequest.of(page, size, Sort.by("loginTime").descending());
        return loginHistoryRepository.findAll(pageable);
    }
}
