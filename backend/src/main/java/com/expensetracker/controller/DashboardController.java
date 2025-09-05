package com.expensetracker.controller;

import com.expensetracker.dto.DashboardStatsDto;
import com.expensetracker.dto.ExpenseDto;
import com.expensetracker.service.DashboardService;
import com.expensetracker.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "http://localhost:3000")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private ExpenseService expenseService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getDashboardStats(Authentication authentication) {
        String username = authentication.getName();
        DashboardStatsDto stats = dashboardService.getDashboardStats(username);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/recent-expenses")
    public ResponseEntity<List<ExpenseDto>> getRecentExpenses(
            Authentication authentication,
            @RequestParam(defaultValue = "5") int limit) {
        String username = authentication.getName();
        List<ExpenseDto> recentExpenses = expenseService.getRecentExpenses(username, limit);
        return ResponseEntity.ok(recentExpenses);
    }
}
