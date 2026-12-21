package com.studentbudget.service;

import com.studentbudget.Transaction;
import com.studentbudget.entity.Budget;
import com.studentbudget.entity.User;
import com.studentbudget.repository.BudgetRepository;
import com.studentbudget.repository.TransactionRepository;
import com.studentbudget.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository,
            UserRepository userRepository) {

        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));
    }

    public List<Map<String, Object>> getBudgets(
            String email, Integer month, Integer year) {

        User user = getUser(email);

        List<Budget> budgets =
                budgetRepository.findByUser_UserIdAndMonthAndYear(
                        user.getUserId(), month, year);

        List<Transaction> transactions =
                transactionRepository.findByUser_UserId(
                        user.getUserId());

        List<Map<String, Object>> result = new ArrayList<>();

        for (Budget budget : budgets) {

            BigDecimal spent = BigDecimal.ZERO;

            for (Transaction transaction : transactions) {

                if (transaction.getType() == null ||
                    transaction.getAmount() == null ||
                    transaction.getDate() == null) {
                    continue;
                }

                boolean isExpense =
                        transaction.getType().trim()
                                .equalsIgnoreCase("EXPENSE");

                boolean sameCategory =
                        transaction.getCategory() != null &&
                        transaction.getCategory().trim()
                                .equalsIgnoreCase(budget.getCategory().trim());

                boolean sameMonth =
                        transaction.getDate().getMonthValue()
                                == budget.getMonth();

                boolean sameYear =
                        transaction.getDate().getYear()
                                == budget.getYear();

                if (isExpense && sameCategory &&
                    sameMonth && sameYear) {

                    spent = spent.add(transaction.getAmount());
                }
            }

            BigDecimal remaining =
                    budget.getMonthlyLimit().subtract(spent);

            double percentage = 0;

            if (budget.getMonthlyLimit().compareTo(BigDecimal.ZERO) > 0) {
                percentage = spent
                        .multiply(BigDecimal.valueOf(100))
                        .divide(budget.getMonthlyLimit(), 2,
                                java.math.RoundingMode.HALF_UP)
                        .doubleValue();
            }

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("id", budget.getId());
            item.put("category", budget.getCategory());
            item.put("monthlyLimit", budget.getMonthlyLimit());
            item.put("month", budget.getMonth());
            item.put("year", budget.getYear());
            item.put("spent", spent);
            item.put("remaining", remaining);
            item.put("percentageSpent", percentage);
            item.put("overBudget",
                    spent.compareTo(budget.getMonthlyLimit()) > 0);

            result.add(item);
        }

        return result;
    }

    public Budget addBudget(Budget budget, String email) {

        User user = getUser(email);

        validateBudget(budget);

        boolean exists =
                budgetRepository
                        .existsByUser_UserIdAndCategoryAndMonthAndYear(
                                user.getUserId(),
                                budget.getCategory().trim(),
                                budget.getMonth(),
                                budget.getYear());

        if (exists) {
            throw new IllegalArgumentException(
                    "Budget already exists for this category and month");
        }

        budget.setCategory(budget.getCategory().trim());
        budget.setUser(user);

        return budgetRepository.save(budget);
    }

    public Budget updateBudget(
            Long id, Budget updatedBudget, String email) {

        User user = getUser(email);

        Budget budget = budgetRepository
                .findByIdAndUser_UserId(id, user.getUserId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Budget not found"));

        validateBudget(updatedBudget);

        String category = updatedBudget.getCategory().trim();

        List<Budget> existingBudgets =
                budgetRepository.findByUser_UserIdAndMonthAndYear(
                        user.getUserId(),
                        updatedBudget.getMonth(),
                        updatedBudget.getYear());

        for (Budget existing : existingBudgets) {
            if (!existing.getId().equals(id) &&
                existing.getCategory().equalsIgnoreCase(category)) {
                throw new IllegalArgumentException(
                        "Budget already exists for this category and month");
            }
        }

        budget.setCategory(category);
        budget.setMonthlyLimit(updatedBudget.getMonthlyLimit());
        budget.setMonth(updatedBudget.getMonth());
        budget.setYear(updatedBudget.getYear());

        return budgetRepository.save(budget);
    }

    public void deleteBudget(Long id, String email) {

        User user = getUser(email);

        Budget budget = budgetRepository
                .findByIdAndUser_UserId(id, user.getUserId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Budget not found"));

        budgetRepository.delete(budget);
    }

    private void validateBudget(Budget budget) {

        if (budget.getCategory() == null ||
            budget.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Category is required");
        }

        if (budget.getMonthlyLimit() == null ||
            budget.getMonthlyLimit().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Monthly limit must be greater than zero");
        }

        if (budget.getMonth() == null ||
            budget.getMonth() < 1 ||
            budget.getMonth() > 12) {
            throw new IllegalArgumentException(
                    "Month must be between 1 and 12");
        }

        if (budget.getYear() == null ||
            budget.getYear() < 2000 ||
            budget.getYear() > LocalDate.now().getYear() + 10) {
            throw new IllegalArgumentException(
                    "Invalid year");
        }
    }
}