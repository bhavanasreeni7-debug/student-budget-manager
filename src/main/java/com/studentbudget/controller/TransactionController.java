package com.studentbudget.controller;

import com.studentbudget.Transaction;
import com.studentbudget.service.TransactionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    // Add income or expense
    @PostMapping
    public Transaction addTransaction(
            @RequestBody Transaction transaction) {
        return service.addTransaction(transaction);
    }

    // View transaction history
    @GetMapping
    public List<Transaction> getAllTransactions() {
        return service.getAllTransactions();
    }

    // Delete transaction
    @DeleteMapping("/{id}")
    public String deleteTransaction(@PathVariable Long id) {
        service.deleteTransaction(id);
        return "Transaction deleted successfully";
    }
}