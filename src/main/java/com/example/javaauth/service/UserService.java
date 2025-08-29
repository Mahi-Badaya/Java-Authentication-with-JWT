package com.example.javaauth.service;

import com.example.javaauth.dto.UserRegistrationDto;
import com.example.javaauth.dto.UserResponseDto;
import com.example.javaauth.model.User;
import com.example.javaauth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    // Register a new user
    public UserResponseDto registerUser(UserRegistrationDto registrationDto) {
        // Check if username already exists
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        // Create new user -updated database
        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        
        // Save user to database
        User savedUser = userRepository.save(user);
        
        // Return user response (without password)
        return new UserResponseDto(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail());
    }
    
    // Get all users
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserResponseDto(user.getId(), user.getUsername(), user.getEmail()))
                .collect(Collectors.toList());
    }
    
    // Get user by ID
    public UserResponseDto getUserById(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            User foundUser = user.get();
            return new UserResponseDto(foundUser.getId(), foundUser.getUsername(), foundUser.getEmail());
        } else {
            throw new RuntimeException("User not found");
        }
    }
    
    // Get user by username
    public UserResponseDto getUserByUsername(String username) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent()) {
            User foundUser = user.get();
            return new UserResponseDto(foundUser.getId(), foundUser.getUsername(), foundUser.getEmail());
        } else {
            throw new RuntimeException("User not found");
        }
    }
    
    // Update user
    public UserResponseDto updateUser(Long id, UserRegistrationDto updateDto) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // Update fields if provided
            if (updateDto.getUsername() != null && !updateDto.getUsername().isEmpty()) {
                user.setUsername(updateDto.getUsername());
            }
            if (updateDto.getEmail() != null && !updateDto.getEmail().isEmpty()) {
                user.setEmail(updateDto.getEmail());
            }
            if (updateDto.getPassword() != null && !updateDto.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(updateDto.getPassword()));
            }
            
            User savedUser = userRepository.save(user);
            return new UserResponseDto(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail());
        } else {
            throw new RuntimeException("User not found");
        }
    }
    
    // Delete user
    public void deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
        } else {
            throw new RuntimeException("User not found");
        }
    }
    
    // Authenticate user (for login)
    public User authenticateUser(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(password, user.getPassword())) {
                return user;
            }
        }
        throw new RuntimeException("Invalid username or password");
    }
}