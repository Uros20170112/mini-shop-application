package com.example.minishop.service;

import com.example.minishop.auth.dto.CartItemDto;
import com.example.minishop.models.CartItem;
import com.example.minishop.models.Product;
import com.example.minishop.repository.CartItemRepository;
import com.example.minishop.repository.ProductRepository;
import com.example.minishop.models.User;
import com.example.minishop.repository.UserRepository;
import com.example.minishop.web.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {
    
    private final CartItemRepository carts;
    private final ProductRepository products;
    private final UserRepository users;
    
    public CartService(CartItemRepository carts, ProductRepository products, UserRepository users) {
        this.carts = carts;
        this.products = products;
        this.users = users;
    }
    
    @Transactional
    public CartItemDto addItem(Long userId, Long productId, int qty) {
        User user = users.findById(userId).orElseThrow(() ->
                new ResourceNotFoundException("User " + userId + " not found"));
        Product product = products.findById(productId).orElseThrow(() ->
                new ResourceNotFoundException("Product " + productId + " not found"));
        
        CartItem item = carts.findByUserIdAndProductId(userId, productId)
                .orElseGet(() -> {
                    CartItem ci = new CartItem();
                    ci.setUser(user);
                    ci.setProduct(product);
                    ci.setQuantity(0);
                    return ci;
                });
        
        item.setQuantity(item.getQuantity() + qty);
        CartItem saved = carts.save(item);
        return toDto(saved);
    }
    
    @Transactional(readOnly = true)
    public List<CartItemDto> getCart(Long userId) {
        return carts.findByUserId(userId).stream().map(this::toDto).toList();
    }
    
    @Transactional
    public CartItemDto updateItem(Long userId, Long cartItemId, int qty) {
        CartItem item = (CartItem) carts.findByIdAndUserId(cartItemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item " + cartItemId + " not found"));
        item.setQuantity(qty);
        return toDto(item);
    }
    
    @Transactional
    public void removeItem(Long userId, Long cartItemId) {
        CartItem item = (CartItem) carts.findByIdAndUserId(cartItemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item " + cartItemId + " not found"));
        carts.delete(item);
    }
    
    private CartItemDto toDto(CartItem item) {
        Product p = item.getProduct();
        return new CartItemDto(
                item.getId(),
                p.getId(),
                p.getName(),
                p.getPrice(),
                item.getQuantity()
        );
    }
}
