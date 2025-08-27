package com.example.minishop.controller;

import com.example.minishop.models.Product;
import com.example.minishop.repository.ProductRepository;
import com.example.minishop.web.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/products")
@Tag(name = "Admin Products")
public class AdminProductController {
    private final ProductRepository repo;

    public AdminProductController(ProductRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> create(@Valid @RequestBody Product p) {
        p.setId(null);
        return ResponseEntity.status(201).body(repo.save(p));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Product update(@PathVariable Long id, @Valid @RequestBody Product payload) {
        var p = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
        p.setName(payload.getName());
        p.setDescription(payload.getDescription());
        p.setCategory(payload.getCategory());
        p.setPrice(payload.getPrice());
        p.setStock(payload.getStock());
        return repo.save(p);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Product " + id + " not found");
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
