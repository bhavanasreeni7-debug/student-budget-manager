package com.studentbudget.repository;

import com.studentbudget.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUser_UserIdAndMonthAndYear(
            Long userId, Integer month, Integer year);

    Optional<Budget> findByIdAndUser_UserId(
            Long id, Long userId);

    boolean existsByUser_UserIdAndCategoryAndMonthAndYear(
            Long userId, String category, Integer month, Integer year);
}