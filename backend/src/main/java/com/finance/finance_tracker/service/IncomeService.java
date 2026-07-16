package com.finance.finance_tracker.service;

import com.finance.finance_tracker.dto.IncomeDTO;
import com.finance.finance_tracker.entity.Income;
import com.finance.finance_tracker.entity.User;
import com.finance.finance_tracker.exception.ResourceNotFoundException;
import com.finance.finance_tracker.repository.IncomeRepository;
import com.finance.finance_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    public List<IncomeDTO> getAllIncome(Long userId) {
        return incomeRepository
                .findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public IncomeDTO getIncomeById(Long incomeId, Long userId) {
        Income income = findAndVerifyOwnership(incomeId, userId);
        return toDTO(income);
    }

    public IncomeDTO createIncome(IncomeDTO dto, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Income income = new Income();
        income.setAmount(dto.getAmount());
        income.setSource(dto.getSource());
        income.setDate(dto.getDate());
        income.setDescription(dto.getDescription());
        income.setUser(user);
        Income saved = incomeRepository.save(income);

        return toDTO(saved);
    }

    public IncomeDTO updateIncome(Long incomeId, IncomeDTO dto, Long userId) {
        Income income = findAndVerifyOwnership(incomeId, userId);

        income.setAmount(dto.getAmount());
        income.setSource(dto.getSource());
        income.setDate(dto.getDate());
        income.setDescription(dto.getDescription());
        return toDTO(incomeRepository.save(income));
    }

    public void deleteIncome(Long incomeId, Long userId) {
        Income income = findAndVerifyOwnership(incomeId, userId);
        incomeRepository.delete(income);
    }

    private Income findAndVerifyOwnership(Long incomeId, Long userId) {

        Income income = incomeRepository.findById(incomeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("IncomeService", incomeId));
        if (!income.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't own this income record");
        }
        return income;
    }

    private IncomeDTO toDTO(Income income) {
        IncomeDTO dto = new IncomeDTO();
        dto.setId(income.getId());
        dto.setAmount(income.getAmount());
        dto.setSource(income.getSource());
        dto.setDate(income.getDate());
        dto.setDescription(income.getDescription());
        return dto;
    }


}
