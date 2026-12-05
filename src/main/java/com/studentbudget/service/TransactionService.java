package com.studentbudget.service;

import com.studentbudget.Transaction;
import com.studentbudget.entity.User;
import com.studentbudget.repository.TransactionRepository;
import com.studentbudget.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final UserRepository userRepository;

    public TransactionService(TransactionRepository repository,
                              UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));
    }

    public Transaction addTransaction(Transaction transaction, String email) {
        User user = getCurrentUser(email);
        transaction.setUser(user);
        return repository.save(transaction);
    }

    public List<Transaction> getAllTransactions(String email) {
        User user = getCurrentUser(email);
        return repository.findByUser_UserId(user.getUserId());
    }

    public void deleteTransaction(Long id, String email) {
        User user = getCurrentUser(email);

        Transaction transaction = repository
                .findByIdAndUser_UserId(id, user.getUserId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Transaction not found"));

        repository.delete(transaction);
    }
}