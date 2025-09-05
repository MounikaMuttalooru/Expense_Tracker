package com.expensetracker.service;

import com.expensetracker.dto.DashboardStatsDto;
import com.expensetracker.dto.CategoryStatsDto;
import com.expensetracker.entity.User;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.Category;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    public DashboardStatsDto getDashboardStats(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return new DashboardStatsDto(BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        User user = userOpt.get();

        // Get total expenses
        BigDecimal totalExpenses = expenseRepository.getTotalExpensesByUser(user.getId());
        if (totalExpenses == null) {
            totalExpenses = BigDecimal.ZERO;
        }

        // Get total categories
        int totalCategories = categoryRepository.countByUser(user.getId());

        // Get monthly expenses (current month)
        YearMonth currentMonth = YearMonth.now();
        LocalDate startOfMonth = currentMonth.atDay(1);
        LocalDate endOfMonth = currentMonth.atEndOfMonth();
        
        BigDecimal monthlyExpenses = expenseRepository.getExpensesByUserAndDateRange(
            user.getId(), startOfMonth, endOfMonth);
        if (monthlyExpenses == null) {
            monthlyExpenses = BigDecimal.ZERO;
        }

        // Calculate average daily expenses (last 30 days)
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        BigDecimal last30DaysExpenses = expenseRepository.getExpensesByUserAndDateRange(
            user.getId(), thirtyDaysAgo, LocalDate.now());
        if (last30DaysExpenses == null) {
            last30DaysExpenses = BigDecimal.ZERO;
        }

        BigDecimal averageDailyExpenses = last30DaysExpenses.divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP);

        // Get top categories
        List<CategoryStatsDto> topCategories = getTopCategories(user.getId());

        DashboardStatsDto stats = new DashboardStatsDto(totalExpenses, totalCategories, monthlyExpenses, averageDailyExpenses);
        stats.setTopCategories(topCategories);
        return stats;
    }

    private List<CategoryStatsDto> getTopCategories(UUID userId) {
        List<Expense> expenses = expenseRepository.findByUser_IdOrderByExpenseDateDesc(userId);
        
        // Group expenses by category and calculate totals
        Map<UUID, BigDecimal> categoryTotals = expenses.stream()
            .collect(Collectors.groupingBy(
                expense -> expense.getCategory().getId(),
                Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
            ));

        // Get total expenses for percentage calculation
        BigDecimal totalAmount = categoryTotals.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Convert to CategoryStatsDto
        return categoryTotals.entrySet().stream()
            .map(entry -> {
                UUID categoryId = entry.getKey();
                BigDecimal amount = entry.getValue();
                Category category = categoryRepository.findById(categoryId).orElse(null);
                
                double percentage = totalAmount.compareTo(BigDecimal.ZERO) > 0 
                    ? amount.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                    : 0.0;

                return new CategoryStatsDto(
                    category != null ? category.getName() : "Unknown",
                    amount,
                    percentage,
                    category != null ? category.getColor() : "#6B7280"
                );
            })
            .sorted((a, b) -> b.getAmount().compareTo(a.getAmount()))
            .limit(5)
            .collect(Collectors.toList());
    }
}
