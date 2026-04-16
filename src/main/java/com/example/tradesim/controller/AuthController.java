package com.example.tradesim.controller;

import com.example.tradesim.dto.ChangePasswordRequest;
import com.example.tradesim.dto.LoginRequest;
import com.example.tradesim.dto.LoginResponse;
import com.example.tradesim.dto.RegisterRequest;
import com.example.tradesim.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RequestMapping("/api/auth")
@RestController
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @RequestBody ChangePasswordRequest request,
            Principal principal) {  // Spring injects the logged-in username automatically
        authService.changePassword(principal.getName(), request);
        return ResponseEntity.ok("Password changed successfully");
    }
}
