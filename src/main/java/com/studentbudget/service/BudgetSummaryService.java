
package com.studentbudget.service;

import com.studentbudget.Transaction;
import com.studentbudget.entity.User;
import com.studentbudget.repository.TransactionRepository;
import com.studentbudget.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BudgetSummaryService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public BudgetSummaryService(
            TransactionRepository transactionRepository,
            UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    public Map<String, BigDecimal> getBudgetSummary(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));

        List<Transaction> transactions =
                transactionRepository.findByUser_UserId(user.getUserId());

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            String type = transaction.getType();

            if (type == null || transaction.getAmount() == null) {
                continue;
            }

            if (type.trim().equalsIgnoreCase("INCOME")) {
                totalIncome = totalIncome.add(transaction.getAmount());
            }
            else if (type.trim().equalsIgnoreCase("EXPENSE")) {
                totalExpense = totalExpense.add(transaction.getAmount());
            }
        }

        BigDecimal balance = totalIncome.subtract(totalExpense);

        Map<String, BigDecimal> summary = new HashMap<>();

        summary.put("totalIncome", totalIncome);
        summary.put("totalExpense", totalExpense);
        summary.put("balance", balance);

        return summary;
    }
}
