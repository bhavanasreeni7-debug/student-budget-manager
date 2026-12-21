package com.studentbudget.controller;

import com.studentbudget.entity.Budget;
import com.studentbudget.service.BudgetService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/budgets")
@CrossOrigin(origins = "*")
public class BudgetController {

    private final BudgetService service;

    public BudgetController(BudgetService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getBudgets(
            @RequestParam Integer month,
            @RequestParam Integer year,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getBudgets(
                        authentication.getName(), month, year));
    }

    @PostMapping
    public ResponseEntity<Budget> addBudget(
            @RequestBody Budget budget,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.addBudget(budget, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Budget> updateBudget(
            @PathVariable Long id,
            @RequestBody Budget budget,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.updateBudget(
                        id, budget, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBudget(
            @PathVariable Long id,
            Authentication authentication) {

        service.deleteBudget(id, authentication.getName());

        return ResponseEntity.ok("Budget deleted successfully");
    }
}