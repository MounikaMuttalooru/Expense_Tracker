package com.expensetracker.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardStatsDto {
    private BigDecimal totalExpenses;
    private int totalCategories;
    private BigDecimal monthlyExpenses;
    private BigDecimal averageDailyExpenses;
    private List<CategoryStatsDto> topCategories;

    public DashboardStatsDto() {}

    public DashboardStatsDto(BigDecimal totalExpenses, int totalCategories, 
                           BigDecimal monthlyExpenses, BigDecimal averageDailyExpenses) {
        this.totalExpenses = totalExpenses;
        this.totalCategories = totalCategories;
        this.monthlyExpenses = monthlyExpenses;
        this.averageDailyExpenses = averageDailyExpenses;
    }

    // Getters and Setters
    public BigDecimal getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(BigDecimal totalExpenses) {
        this.totalExpenses = totalExpenses;
    }

    public int getTotalCategories() {
        return totalCategories;
    }

    public void setTotalCategories(int totalCategories) {
        this.totalCategories = totalCategories;
    }

    public BigDecimal getMonthlyExpenses() {
        return monthlyExpenses;
    }

    public void setMonthlyExpenses(BigDecimal monthlyExpenses) {
        this.monthlyExpenses = monthlyExpenses;
    }

    public BigDecimal getAverageDailyExpenses() {
        return averageDailyExpenses;
    }

    public void setAverageDailyExpenses(BigDecimal averageDailyExpenses) {
        this.averageDailyExpenses = averageDailyExpenses;
    }

    public List<CategoryStatsDto> getTopCategories() {
        return topCategories;
    }

    public void setTopCategories(List<CategoryStatsDto> topCategories) {
        this.topCategories = topCategories;
    }
}
