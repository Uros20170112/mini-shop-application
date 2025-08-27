package com.example.minishop.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank @Size(max = 255)
    private String name;
    
    @Size(max = 4000)
    private String description;
    
    @Size(max = 120)
    private String category;
    
    @NotNull @DecimalMin(value = "0.0", inclusive = true)
    @Digits(integer = 10, fraction = 2)
    private BigDecimal price;
    
    @Min(0)
    private int stock;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @Column(name = "updated_at")
    private Instant updatedAt;
    
    @PrePersist
    void onCreate() { this.createdAt = Instant.now(); }
    
    @PreUpdate
    void onUpdate() { this.updatedAt = Instant.now(); }
    
}
