package com.finance.finance_tracker.service;

import com.finance.finance_tracker.dto.ExpenseDTO;
import com.finance.finance_tracker.entity.Expense;
import com.finance.finance_tracker.entity.User;
import com.finance.finance_tracker.exception.ResourceNotFoundException;
import com.finance.finance_tracker.repository.ExpenseRepository;
import com.finance.finance_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public List<ExpenseDTO> getAllExpenses(Long userId) {
        return expenseRepository
                .findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ExpenseDTO getExpenseById(Long expenseId, Long userId) {
        Expense expense = findAndVerifyOwnership(expenseId, userId);
        return toDTO(expense);
    }

    public ExpenseDTO createExpense(ExpenseDTO dto, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Expense expense = new Expense();
        expense.setAmount(dto.getAmount());
        expense.setCategory(dto.getCategory());
        expense.setDate(dto.getDate());
        expense.setDescription(dto.getDescription());
        expense.setUser(user);
        Expense saved = expenseRepository.save(expense);
        return toDTO(saved);
    }

    public ExpenseDTO updateExpense(Long expenseId, ExpenseDTO dto, Long userId) {
        Expense expense = findAndVerifyOwnership(expenseId, userId);
        expense.setAmount(dto.getAmount());
        expense.setCategory(dto.getCategory());
        expense.setDate(dto.getDate());
        expense.setDescription(dto.getDescription());
        return toDTO(expenseRepository.save(expense));
    }

    public void deleteExpense(Long expenseId, Long userId) {
        Expense expense = findAndVerifyOwnership(expenseId, userId);
        expenseRepository.delete(expense);
    }

    private Expense findAndVerifyOwnership(Long expenseId, Long userId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("ExpenseService", expenseId));
        if (!expense.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't own this expense");
        }
        return expense;
    }

    private ExpenseDTO toDTO(Expense expense) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(expense.getId());
        dto.setAmount(expense.getAmount());
        dto.setCategory(expense.getCategory());
        dto.setDate(expense.getDate());
        dto.setDescription(expense.getDescription());
        return dto;
    }

}
