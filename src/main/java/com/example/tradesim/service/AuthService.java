package com.example.tradesim.service;

import com.example.tradesim.dto.ChangePasswordRequest;
import com.example.tradesim.dto.LoginRequest;
import com.example.tradesim.dto.LoginResponse;
import com.example.tradesim.dto.RegisterRequest;
import com.example.tradesim.entity.User;
import com.example.tradesim.repository.UserRepository;
import com.example.tradesim.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * AuthService handles all authentication related business logic, including user registration, login, password management
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil; //generates and validates JWT tokens

    /**
     * New account registration
     * @param request username, email and passwork
     * @return LoginResponse containing JWT token, username and starting balance
     */

    //Check if username already exits
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already taken");
        }

        //Create a user object and populate its field
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); //Hash password before saving
        userRepository.save(user);

        //Generate a JWT token containing the username
        String token = jwtUtil.generateToken(user.getUsername());
        return new LoginResponse(token, user.getUsername(), user.getBalance());
    }

    /**
     * Existing user log in
     * Find the user by username, verifies the password matching the stored hash,return a new JWT token
     * @param request username, password
     * @return LoginResponse containing JWT token, username and current balance
     */

    //Check if username exists
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
    //Check password matches
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials"); //Never tell user which is wrong (security)
        }
    // Generate a fresh JWT token for this login session
        String token = jwtUtil.generateToken(user.getUsername());
        return new LoginResponse(token, user.getUsername(), user.getBalance());
    }

    /**
     * Changes the password for an authenticated user.
     * Verifies the current password first, then saves the new hashed password.
     *
     * @param username the currently logged in user (extracted from JWT token)
     * @param request contains currentPassword and newPassword
     */
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        } //verify current password is correct

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }// Hash new password and save it
     //The old hash is completely replaced — BCrypt generates a new each time
}

