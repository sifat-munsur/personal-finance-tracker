package com.finance.finance_tracker.controller;

import com.finance.finance_tracker.dto.DashboardDTO;
import com.finance.finance_tracker.service.DashboardService;
import com.finance.finance_tracker.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final JwtUtil jwtUtil;

    private Long getUserId(String authHeader) {
        String token = authHeader.substring(7);
        return jwtUtil.extractUserId(token);
    }

    @GetMapping
    public ResponseEntity<DashboardDTO> getDashboard(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        DashboardDTO dashboard = dashboardService.getDashboardData(userId);
        return ResponseEntity.ok(dashboard);
    }



}
