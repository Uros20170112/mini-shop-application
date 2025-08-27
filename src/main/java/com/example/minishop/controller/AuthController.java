package com.example.minishop.controller;

import com.example.minishop.auth.AuthService;
import com.example.minishop.auth.dto.AuthResponse;
import com.example.minishop.auth.dto.LoginRequest;
import com.example.minishop.auth.dto.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth")
public class AuthController {
    
    private final AuthService auth;
    
    public AuthController(AuthService auth) {
        this.auth = auth;
    }
    
    @PostMapping("/register")
    @Operation(summary = "Register new user")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest req) {
        auth.register(req.getEmail(), req.getPassword());
        return ResponseEntity.status(201).build();
    }
    
    @PostMapping("/login")
    @Operation(summary = "Login and receive JWT")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        String token = auth.login(req.getEmail(), req.getPassword());
        return new AuthResponse(token, auth.getExpirationMs() / 1000);
    }
}
