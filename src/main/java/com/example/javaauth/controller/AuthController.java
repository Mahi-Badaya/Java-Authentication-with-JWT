package com.example.javaauth.controller;

import com.example.javaauth.dto.LoginDto;
import com.example.javaauth.dto.UserRegistrationDto;
import com.example.javaauth.dto.UserResponseDto;
import com.example.javaauth.service.JwtService;
import com.example.javaauth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtService jwtService;
    
    // POST /api/auth/register - Register a new user
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        try {
            UserResponseDto newUser = userService.registerUser(registrationDto);
            
            // Generate JWT token for the new user
            String token = jwtService.generateToken(newUser.getUsername());
            
            // Create response with user info and token
            Map<String, Object> response = new HashMap<>();
            response.put("user", newUser);
            response.put("token", token);
            response.put("message", "User registered successfully");
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    // POST /api/auth/login - Login user
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(@Valid @RequestBody LoginDto loginDto) {
        try {
            // Authenticate user
            var user = userService.authenticateUser(loginDto.getUsername(), loginDto.getPassword());
            
            // Generate JWT token
            String token = jwtService.generateToken(user.getUsername());
            
            // Create user response (without password)
            UserResponseDto userResponse = new UserResponseDto(user.getId(), user.getUsername(), user.getEmail());
            
            // Create response with user info and token
            Map<String, Object> response = new HashMap<>();
            response.put("user", userResponse);
            response.put("token", token);
            response.put("message", "Login successful");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }
    
    // GET /api/auth/validate - Validate JWT token
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            // Extract token from "Bearer <token>" format
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new RuntimeException("Invalid authorization header");
            }
            
            String token = authHeader.substring(7); // Remove "Bearer " prefix
            String username = jwtService.extractUsername(token);
            
            // Get user details
            UserResponseDto user = userService.getUserByUsername(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("valid", true);
            response.put("user", user);
            response.put("message", "Token is valid");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("error", "Invalid token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }
}