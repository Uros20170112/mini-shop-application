package com.example.minishop.security;

import com.example.minishop.util.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

public class UserPrincipal {
    private final Long id;
    private final String email;
    private final Role role;
    
    public UserPrincipal(Long id, String email, Role role) {
        this.id = id;
        this.email = email;
        this.role = role;
    }
    
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    
    public Collection<? extends GrantedAuthority> authorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}
