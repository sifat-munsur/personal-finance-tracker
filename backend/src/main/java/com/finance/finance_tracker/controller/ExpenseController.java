package com.finance.finance_tracker.controller;

import com.finance.finance_tracker.dto.ExpenseDTO;
import com.finance.finance_tracker.entity.Expense;
import com.finance.finance_tracker.repository.ExpenseRepository;
import com.finance.finance_tracker.service.ExpenseService;
import com.finance.finance_tracker.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;
    private final JwtUtil jwtUtil;

    private Long getUserId(String authHeader) {
        String token = authHeader.substring(7);
        return jwtUtil.extractUserId(token);
    }

    @GetMapping
    public ResponseEntity<List<ExpenseDTO>> getAllExpenses(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        return ResponseEntity.ok(expenseService.getAllExpenses(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDTO> getExpenseById(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        return ResponseEntity.ok(expenseService.getExpenseById(id, userId));
    }

    @PostMapping
    public ResponseEntity<ExpenseDTO> createExpense(
            @Valid @RequestBody ExpenseDTO dto,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        ExpenseDTO created = expenseService.createExpense(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDTO> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseDTO dto,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        return ResponseEntity.ok(expenseService.updateExpense(id, dto, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = getUserId(authHeader);
        expenseService.deleteExpense(id, userId);
        return ResponseEntity.noContent().build();
    }

}
