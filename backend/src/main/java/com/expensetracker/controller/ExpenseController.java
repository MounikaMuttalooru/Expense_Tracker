package com.expensetracker.controller;

import com.expensetracker.dto.ExpenseDto;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/expenses")
@CrossOrigin(origins = "http://localhost:3000")
public class ExpenseController {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExpenseService expenseService;

    @GetMapping
    public ResponseEntity<List<ExpenseDto>> getAllExpenses(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = userOpt.get();
        List<Expense> expenses = expenseRepository.findByUser_IdOrderByExpenseDateDesc(user.getId());
        List<ExpenseDto> expenseDtos = expenses.stream()
            .map(expenseService::convertToExpenseDto)
            .toList();

        return ResponseEntity.ok(expenseDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDto> getExpenseById(@PathVariable UUID id, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = userOpt.get();
        Optional<Expense> expenseOpt = expenseRepository.findById(id);
        
        if (expenseOpt.isEmpty() || !expenseOpt.get().getUser().getId().equals(user.getId())) {
            return ResponseEntity.notFound().build();
        }

        ExpenseDto expenseDto = expenseService.convertToExpenseDto(expenseOpt.get());
        return ResponseEntity.ok(expenseDto);
    }

    @PostMapping
    public ResponseEntity<ExpenseDto> createExpense(@RequestBody ExpenseDto expenseDto, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = userOpt.get();
        
        // Create new expense entity
        Expense expense = new Expense();
        expense.setTitle(expenseDto.getDescription()); // Using description as title
        expense.setDescription(expenseDto.getDescription());
        expense.setAmount(expenseDto.getAmount());
        expense.setExpenseDate(expenseDto.getDate().toLocalDate());
        expense.setUser(user);
        
        // TODO: Set category if categoryId is provided
        
        Expense savedExpense = expenseRepository.save(expense);
        ExpenseDto savedExpenseDto = expenseService.convertToExpenseDto(savedExpense);
        
        return ResponseEntity.ok(savedExpenseDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDto> updateExpense(@PathVariable UUID id, @RequestBody ExpenseDto expenseDto, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = userOpt.get();
        Optional<Expense> expenseOpt = expenseRepository.findById(id);
        
        if (expenseOpt.isEmpty() || !expenseOpt.get().getUser().getId().equals(user.getId())) {
            return ResponseEntity.notFound().build();
        }

        Expense expense = expenseOpt.get();
        expense.setTitle(expenseDto.getDescription()); // Using description as title
        expense.setDescription(expenseDto.getDescription());
        expense.setAmount(expenseDto.getAmount());
        expense.setExpenseDate(expenseDto.getDate().toLocalDate());
        
        // TODO: Update category if categoryId is provided
        
        Expense savedExpense = expenseRepository.save(expense);
        ExpenseDto savedExpenseDto = expenseService.convertToExpenseDto(savedExpense);
        
        return ResponseEntity.ok(savedExpenseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable UUID id, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = userOpt.get();
        Optional<Expense> expenseOpt = expenseRepository.findById(id);
        
        if (expenseOpt.isEmpty() || !expenseOpt.get().getUser().getId().equals(user.getId())) {
            return ResponseEntity.notFound().build();
        }

        expenseRepository.delete(expenseOpt.get());
        return ResponseEntity.noContent().build();
    }
}
