package com.expensetracker.config;

import com.expensetracker.entity.User;
import com.expensetracker.entity.Category;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create demo user if it doesn't exist
        if (!userRepository.existsByUsername("demo")) {
            User demoUser = new User();
            demoUser.setUsername("demo");
            demoUser.setEmail("demo@example.com");
            demoUser.setPasswordHash(passwordEncoder.encode("password123"));
            demoUser.setFirstName("Demo");
            demoUser.setLastName("User");
            demoUser.setIsActive(true);
            demoUser.setCreatedAt(LocalDateTime.now());
            demoUser.setUpdatedAt(LocalDateTime.now());
            
            User savedUser = userRepository.save(demoUser);
            System.out.println("Demo user created: demo / password123");
            
            // Create default categories for demo user
            createDefaultCategories(savedUser);
        }
    }

    private void createDefaultCategories(User user) {
        String[][] defaultCategories = {
            {"Food & Dining", "Restaurants, groceries, and food delivery", "#EF4444"},
            {"Transportation", "Gas, public transport, rideshare", "#3B82F6"},
            {"Shopping", "Clothing, electronics, general shopping", "#8B5CF6"},
            {"Entertainment", "Movies, games, hobbies", "#EC4899"},
            {"Healthcare", "Medical expenses, insurance", "#10B981"},
            {"Utilities", "Electricity, water, internet, phone", "#F59E0B"},
            {"Housing", "Rent, mortgage, maintenance", "#6366F1"},
            {"Education", "Books, courses, tuition", "#06B6D4"},
            {"Travel", "Vacations, business trips", "#84CC16"},
            {"Other", "Miscellaneous expenses", "#6B7280"}
        };

        for (String[] categoryData : defaultCategories) {
            Category category = new Category();
            category.setName(categoryData[0]);
            category.setDescription(categoryData[1]);
            category.setColor(categoryData[2]);
            category.setUser(user);
            category.setCreatedAt(LocalDateTime.now());
            category.setUpdatedAt(LocalDateTime.now());
            
            categoryRepository.save(category);
        }
        
        System.out.println("Default categories created for demo user");
    }
}
