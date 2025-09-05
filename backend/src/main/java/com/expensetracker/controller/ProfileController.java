package com.expensetracker.controller;

import com.expensetracker.dto.UserDto;
import com.expensetracker.entity.User;
import com.expensetracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/profile")
@CrossOrigin(origins = "http://localhost:3000")
public class ProfileController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<UserDto> getProfile(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
            .orElse(null);
        
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        UserDto userDto = userService.convertToUserDto(user);
        return ResponseEntity.ok(userDto);
    }

    @PutMapping
    public ResponseEntity<UserDto> updateProfile(@RequestBody UserDto userDto, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
            .orElse(null);
        
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        // Update user fields
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setEmail(userDto.getEmail());
        
        User updatedUser = userService.save(user);
        UserDto updatedUserDto = userService.convertToUserDto(updatedUser);
        
        return ResponseEntity.ok(updatedUserDto);
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @RequestBody Map<String, String> passwordRequest, 
            Authentication authentication) {
        String username = authentication.getName();
        String currentPassword = passwordRequest.get("currentPassword");
        String newPassword = passwordRequest.get("newPassword");
        
        if (currentPassword == null || newPassword == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Current password and new password are required");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            boolean success = userService.changePassword(username, currentPassword, newPassword);
            if (success) {
                Map<String, String> successResponse = new HashMap<>();
                successResponse.put("message", "Password changed successfully");
                return ResponseEntity.ok(successResponse);
            } else {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Current password is incorrect");
                return ResponseEntity.badRequest().body(errorResponse);
            }
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error changing password: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
