package com.expensetracker.controller;

import com.expensetracker.dto.AuthRequest;
import com.expensetracker.dto.AuthResponse;
import com.expensetracker.dto.SignupRequest;
import com.expensetracker.dto.UserDto;
import com.expensetracker.entity.User;
import com.expensetracker.service.UserService;
import com.expensetracker.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    authRequest.getUsernameOrEmail(),
                    authRequest.getPassword()
                )
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

            String accessToken = jwtService.generateToken(userDetails, user.getId());
            String refreshToken = jwtService.generateRefreshToken(userDetails, user.getId());

            UserDto userDto = userService.convertToUserDto(user);

            AuthResponse authResponse = new AuthResponse(
                accessToken,
                refreshToken,
                jwtService.getExpirationTime(),
                userDto
            );

            return ResponseEntity.ok(authResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest signupRequest) {
        try {
            // Check if passwords match
            if (!signupRequest.getPassword().equals(signupRequest.getConfirmPassword())) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Passwords do not match");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // Check if username already exists
            if (userService.existsByUsername(signupRequest.getUsername())) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Username already exists");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // Check if email already exists
            if (userService.existsByEmail(signupRequest.getEmail())) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Email already exists");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // Create new user
            User user = userService.createUser(
                signupRequest.getUsername(),
                signupRequest.getEmail(),
                signupRequest.getPassword(),
                signupRequest.getFirstName(),
                signupRequest.getLastName()
            );

            User savedUser = userService.save(user);

            // Generate tokens
            UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(savedUser.getUsername())
                .password(savedUser.getPasswordHash())
                .authorities("ROLE_USER")
                .build();

            String accessToken = jwtService.generateToken(userDetails, savedUser.getId());
            String refreshToken = jwtService.generateRefreshToken(userDetails, savedUser.getId());

            UserDto userDto = userService.convertToUserDto(savedUser);

            AuthResponse authResponse = new AuthResponse(
                accessToken,
                refreshToken,
                jwtService.getExpirationTime(),
                userDto
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error creating account: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken == null || !jwtService.isRefreshToken(refreshToken)) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Invalid refresh token");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            String username = jwtService.extractUsername(refreshToken);
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

            UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .authorities("ROLE_USER")
                .build();

            if (jwtService.validateToken(refreshToken, userDetails)) {
                String newAccessToken = jwtService.generateToken(userDetails, user.getId());
                String newRefreshToken = jwtService.generateRefreshToken(userDetails, user.getId());

                Map<String, Object> response = new HashMap<>();
                response.put("accessToken", newAccessToken);
                response.put("refreshToken", newRefreshToken);
                response.put("tokenType", "Bearer");
                response.put("expiresIn", jwtService.getExpirationTime());

                return ResponseEntity.ok(response);
            } else {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Invalid refresh token");
                return ResponseEntity.badRequest().body(errorResponse);
            }
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Error refreshing token: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
