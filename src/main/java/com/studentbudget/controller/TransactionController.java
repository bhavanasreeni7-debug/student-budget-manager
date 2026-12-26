
package com.studentbudget.controller;

import com.studentbudget.Transaction;
import com.studentbudget.service.TransactionService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping
    public Transaction addTransaction(
            @RequestBody Transaction transaction,
            Authentication authentication) {

        return service.addTransaction(
                transaction, authentication.getName());
    }

    @GetMapping
    public List<Transaction> getAllTransactions(
            Authentication authentication) {

        return service.getAllTransactions(authentication.getName());
    }

    @DeleteMapping("/{id}")
    public String deleteTransaction(
            @PathVariable Long id,
            Authentication authentication) {

        service.deleteTransaction(id, authentication.getName());
        return "Transaction deleted successfully";
    }
}
