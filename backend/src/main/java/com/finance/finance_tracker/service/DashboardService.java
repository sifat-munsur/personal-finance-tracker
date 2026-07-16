package com.finance.finance_tracker.service;

import com.finance.finance_tracker.dto.DashboardDTO;
import com.finance.finance_tracker.dto.ExpenseDTO;
import com.finance.finance_tracker.dto.IncomeDTO;
import com.finance.finance_tracker.entity.Expense;
import com.finance.finance_tracker.entity.Income;
import com.finance.finance_tracker.repository.ExpenseRepository;
import com.finance.finance_tracker.repository.IncomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;

    public DashboardDTO getDashboardData(Long userId) {
        LocalDate firstDay = YearMonth.now().atDay(1);
        LocalDate lastDay = YearMonth.now().atEndOfMonth();
        BigDecimal totalIncome = getTotalIncome(userId, firstDay, lastDay);
        BigDecimal totalExpenses = getTotalExpenses(userId, firstDay, lastDay);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> expensesByCategory =
                getExpensesByCategory(userId, firstDay, lastDay);

        Map<String, BigDecimal> incomeBySource =
                getIncomeBySource(userId, firstDay, lastDay);

        List<DashboardDTO.MonthlyData> monthlyTrend = getMonthlyTrend(userId);

        List<ExpenseDTO> recentExpenses = getRecentExpenses(userId);
        List<IncomeDTO> recentIncome = getRecentIncome(userId);

        return new DashboardDTO(
                totalIncome,
                totalExpenses,
                netBalance,
                expensesByCategory,
                incomeBySource,
                monthlyTrend,
                recentExpenses,
                recentIncome
        );
    }

    private BigDecimal getTotalIncome(Long userId, LocalDate start, LocalDate end) {
        BigDecimal total = incomeRepository
                .sumAmountByUserIdAndDateBetween(userId, start, end);
        return total != null ? total : BigDecimal.ZERO;
    }

    private BigDecimal getTotalExpenses(Long userId, LocalDate start, LocalDate end) {
        BigDecimal total = expenseRepository
                .sumAmountByUserIdAndDateBetween(userId, start, end);
        return total != null ? total : BigDecimal.ZERO;
    }

    private Map<String, BigDecimal> getExpensesByCategory(
            Long userId, LocalDate start, LocalDate end) {

        List<Expense> expenses = expenseRepository
                .findByUserIdAndDateBetween(userId, start, end);

        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Expense::getAmount,
                                BigDecimal::add
                        )
                ));
    }

    private Map<String, BigDecimal> getIncomeBySource(
            Long userId, LocalDate start, LocalDate end) {

        List<Income> incomes = incomeRepository
                .findByUserIdAndDateBetween(userId, start, end);

        return incomes.stream()
                .collect(Collectors.groupingBy(
                        Income::getSource,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Income::getAmount,
                                BigDecimal::add
                        )
                ));
    }

    private List<DashboardDTO.MonthlyData> getMonthlyTrend(Long userId) {
        List<DashboardDTO.MonthlyData> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        for (int i = 5; i >= 0; i--) {
            YearMonth yearMonth = YearMonth.now().minusMonths(i);
            LocalDate start = yearMonth.atDay(1);
            LocalDate end = yearMonth.atEndOfMonth();
            BigDecimal income = getTotalIncome(userId, start, end);
            BigDecimal expenses = getTotalExpenses(userId, start, end);
            BigDecimal balance = income.subtract(expenses);

            trend.add(new DashboardDTO.MonthlyData(
                    yearMonth.format(formatter),
                    income,
                    expenses,
                    balance
            ));
        }

        return trend;
    }

    private List<ExpenseDTO> getRecentExpenses(Long userId) {
        return expenseRepository
                .findByUserIdOrderByDateDesc(userId)
                .stream()
                .limit(5)
                .map(this::expenseToDTO)
                .collect(Collectors.toList());
    }

    private List<IncomeDTO> getRecentIncome(Long userId) {
        return incomeRepository
                .findByUserIdOrderByDateDesc(userId)
                .stream()
                .limit(5)
                .map(this::incomeToDTO)
                .collect(Collectors.toList());
    }

    private ExpenseDTO expenseToDTO(Expense expense) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(expense.getId());
        dto.setAmount(expense.getAmount());
        dto.setCategory(expense.getCategory());
        dto.setDate(expense.getDate());
        dto.setDescription(expense.getDescription());
        return dto;
    }

    private IncomeDTO incomeToDTO(Income income) {
        IncomeDTO dto = new IncomeDTO();
        dto.setId(income.getId());
        dto.setAmount(income.getAmount());
        dto.setSource(income.getSource());
        dto.setDate(income.getDate());
        dto.setDescription(income.getDescription());
        return dto;
    }


}
