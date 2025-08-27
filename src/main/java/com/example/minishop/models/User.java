package com.example.minishop.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import com.example.minishop.util.Role;
import java.time.Instant;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank @Size(max = 64)
    @Column(nullable = false, length = 255)
    private String email;
    
    @NotBlank @Size(max = 32)
    @Column(nullable = false, length = 255)
    private String password;
    
    @NotBlank @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @Column(name = "updated_at")
    private Instant updatedAt;
    
    @PrePersist
    void onCreate() { this.createdAt = Instant.now(); }
    
    @PreUpdate
    void onUpdate() { this.updatedAt = Instant.now(); }
    
}
