package com.expensetracker.dto;

import java.math.BigDecimal;

public class CategoryStatsDto {
    private String name;
    private BigDecimal amount;
    private double percentage;
    private String color;

    public CategoryStatsDto() {}

    public CategoryStatsDto(String name, BigDecimal amount, double percentage, String color) {
        this.name = name;
        this.amount = amount;
        this.percentage = percentage;
        this.color = color;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
