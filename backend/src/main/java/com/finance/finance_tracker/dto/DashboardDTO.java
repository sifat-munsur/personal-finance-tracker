package com.finance.finance_tracker.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {

    // ── Summary numbers ───────────────────────────────────────────
    private BigDecimal totalIncome;
    // Total income for current month
    // Example: 5000.00

    private BigDecimal totalExpenses;
    // Total expenses for current month
    // Example: 3200.00

    private BigDecimal netBalance;
    // totalIncome - totalExpenses
    // Example: 1800.00
    // Negative means the user spent more than they earned

    // ── Breakdown by category ─────────────────────────────────────
    private Map<String, BigDecimal> expensesByCategory;
    // Groups expenses by category with their totals
    // Example:
    // {
    //   "Food": 800.00,
    //   "Transport": 200.00,
    //   "Utilities": 150.00
    // }

    private Map<String, BigDecimal> incomeBySource;
    // Groups income by source with their totals
    // Example:
    // {
    //   "Salary": 4000.00,
    //   "Freelance": 1000.00
    // }

    // ── Monthly trend ─────────────────────────────────────────────
    private List<MonthlyData> monthlyTrend;
    // Last 6 months of income vs expense data
    // Used to draw the line/bar chart in the frontend
    // Example:
    // [
    //   { "month": "January 2026", "income": 5000.00, "expenses": 3200.00 },
    //   { "month": "February 2026", "income": 4800.00, "expenses": 3500.00 }
    // ]

    // ── Recent transactions ───────────────────────────────────────
    private List<ExpenseDTO> recentExpenses;
    // Last 5 expenses — shown in dashboard summary table

    private List<IncomeDTO> recentIncome;
    // Last 5 income records — shown in dashboard summary table

    // ── Nested class for monthly trend data ──────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyData {
        private String month;
        // Format: "January 2026", "February 2026" etc.

        private BigDecimal income;
        // Total income for that month

        private BigDecimal expenses;
        // Total expenses for that month

        private BigDecimal balance;
        // income - expenses for that month
    }

}
