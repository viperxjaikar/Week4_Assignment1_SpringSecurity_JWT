package com.security.controller;

import com.security.dto.AuthResponse;
import com.security.dto.LoginRequest;
import com.security.dto.RegisterRequest;
import com.security.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller — PUBLIC endpoints (no JWT needed).
 * POST /api/auth/register — Register new user
 * POST /api/auth/login    — Login and get JWT token
 *
 * @author Gonuguntala Jaikar Ramu
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return new ResponseEntity<>(authService.register(request), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
