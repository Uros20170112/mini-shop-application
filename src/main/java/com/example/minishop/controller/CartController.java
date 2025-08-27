package com.example.minishop.controller;

import com.example.minishop.auth.dto.AddToCartRequest;
import com.example.minishop.auth.dto.CartItemDto;
import com.example.minishop.auth.dto.UpdateCartItemRequest;
import com.example.minishop.service.CartService;
import com.example.minishop.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@Validated
@Tag(name = "Cart")
public class CartController {
    
    private final CartService service;
    
    public CartController(CartService service) {
        this.service = service;
    }
    
    @PostMapping("/add")
    @Operation(summary = "Add item to cart (JWT required)")
    public ResponseEntity<CartItemDto> add(@Valid @RequestBody AddToCartRequest req) {
        Long userId = SecurityUtils.currentUserId();
        CartItemDto dto = service.addItem(userId, req.getProductId(), req.getQuantity());
        return ResponseEntity.status(201).body(dto);
    }
    
    @GetMapping
    @Operation(summary = "Get current cart (JWT required)")
    public List<CartItemDto> list() {
        Long userId = SecurityUtils.currentUserId();
        return service.getCart(userId);
    }
    
    @PutMapping("/item/{id}")
    @Operation(summary = "Update cart item quantity (JWT required)")
    public CartItemDto update(@PathVariable("id") @Min(1) Long id,
                              @Valid @RequestBody UpdateCartItemRequest req) {
        Long userId = SecurityUtils.currentUserId();
        return service.updateItem(userId, id, req.getQuantity());
    }
    
    @DeleteMapping("/item/{id}")
    @Operation(summary = "Remove cart item (JWT required)")
    public ResponseEntity<Void> delete(@PathVariable("id") @Min(1) Long id) {
        Long userId = SecurityUtils.currentUserId();
        service.removeItem(userId, id);
        return ResponseEntity.noContent().build();
    }
}
