package com.example.userauth.controller;

import com.example.userauth.dto.ResponseDTOs;
import com.example.userauth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getStats() {
        long totalUsers = userRepository.count();
        String lastLoginTime = LocalDateTime.now().minusMinutes(5).toString(); // Mock

        return ResponseEntity.ok(new ResponseDTOs.AdminStatsResponse(totalUsers, lastLoginTime));
    }
}
