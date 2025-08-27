package com.example.minishop.auth;

import com.example.minishop.security.JwtService;
import com.example.minishop.util.Role;
import com.example.minishop.models.User;
import com.example.minishop.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Service
public class AuthService {
    
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final long expirationMs;
    
    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt,
                       @org.springframework.beans.factory.annotation.Value("${jwt.expiration}") long expirationMs) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.expirationMs = expirationMs;
    }
    
    public void register(String email, String rawPassword) {
        Assert.hasText(email, "email required");
        Assert.hasText(rawPassword, "password required");
        if (users.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        User u = new User();
        u.setEmail(email);
        u.setPassword(encoder.encode(rawPassword));
        u.setRole(Role.USER);
        users.save(u);
    }
    
    public String login(String email, String rawPassword) {
        User u = users.findByEmail(email).orElseThrow(() ->
                new org.springframework.security.authentication.BadCredentialsException("Invalid credentials"));
        if (!encoder.matches(rawPassword, u.getPassword())) {
            throw new org.springframework.security.authentication.BadCredentialsException("Invalid credentials");
        }
        return jwt.generateToken(u.getId(), u.getEmail(), u.getRole());
    }
    
    public long getExpirationMs() { return expirationMs; }
}
