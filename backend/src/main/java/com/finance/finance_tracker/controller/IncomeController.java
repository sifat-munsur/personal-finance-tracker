package com.finance.finance_tracker.controller;

import com.finance.finance_tracker.dto.IncomeDTO;
import com.finance.finance_tracker.entity.Income;
import com.finance.finance_tracker.repository.IncomeRepository;
import com.finance.finance_tracker.service.IncomeService;
import com.finance.finance_tracker.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/income")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;
    private final JwtUtil jwtUtil;

    private Long getUserId(String authHeader) {
        String token = authHeader.substring(7);
        return jwtUtil.extractUserId(token);
    }

    @GetMapping
    public ResponseEntity<List<IncomeDTO>> getAllIncome(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        return ResponseEntity.ok(incomeService.getAllIncome(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncomeDTO> getIncomeById(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        return ResponseEntity.ok(incomeService.getIncomeById(id, userId));
    }

    @PostMapping
    public ResponseEntity<IncomeDTO> createIncome(
            @Valid @RequestBody IncomeDTO dto,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        IncomeDTO created = incomeService.createIncome(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncomeDTO> updateIncome(
            @PathVariable Long id,
            @Valid @RequestBody IncomeDTO dto,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        return ResponseEntity.ok(incomeService.updateIncome(id, dto, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncome(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        incomeService.deleteIncome(id, userId);
        return ResponseEntity.noContent().build();
    }

}