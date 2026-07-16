package com.finance.finance_tracker.repository;

import com.finance.finance_tracker.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserIdOrderByDateDesc(Long userId);


    List<Expense> findByUserIdAndDateBetween(
            Long userId,
            LocalDate start,
            LocalDate end
    );

    @Query("SELECT SUM(e.amount) FROM Expense e " +
            "WHERE e.user.id = :userId " +
            "AND e.date BETWEEN :start AND :end")
    BigDecimal sumAmountByUserIdAndDateBetween(
            @Param("userId") Long userId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    List<Expense> findByUserIdAndCategory(Long userId, String category);

}
