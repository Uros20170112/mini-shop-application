package com.example.minishop.service;

import com.example.minishop.auth.dto.CartItemDto;
import com.example.minishop.models.CartItem;
import com.example.minishop.models.Product;
import com.example.minishop.repository.CartItemRepository;
import com.example.minishop.repository.ProductRepository;
import com.example.minishop.models.User;
import com.example.minishop.repository.UserRepository;
import com.example.minishop.service.CartService;
import com.example.minishop.web.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {
    
    @Mock private CartItemRepository carts;
    @Mock private ProductRepository products;
    @Mock private UserRepository users;
    
    @InjectMocks private CartService service;
    
    private static User user(long id) {
        var u = new User();
        u.setId(id);
        u.setEmail("u"+id+"@example.com");
        u.setPassword("x");
        return u;
    }
    
    private static Product product(long id, String name, BigDecimal price) {
        var p = new Product();
        p.setId(id);
        p.setName(name);
        p.setPrice(price);
        p.setStock(100);
        return p;
    }
    
    @Test
    void addItem_createsNew_whenNotExisting() {
        long uid = 1L, pid = 10L;
        when(users.findById(uid)).thenReturn(Optional.of(user(uid)));
        when(products.findById(pid)).thenReturn(Optional.of(product(pid, "Widget", new BigDecimal("9.99"))));
        when(carts.findByUserIdAndProductId(uid, pid)).thenReturn(Optional.empty());
        
        Answer<CartItem> saveAnswer = inv -> {
            CartItem ci = inv.getArgument(0);
            ci.setId(100L);
            return ci;
        };
        when(carts.save(any(CartItem.class))).thenAnswer(saveAnswer);
        
        CartItemDto dto = service.addItem(uid, pid, 2);
        
        assertEquals(100L, dto.getId());
        assertEquals(pid, dto.getProductId());
        assertEquals(2, dto.getQuantity());
        assertEquals(new BigDecimal("19.98"), dto.getLineTotal());
        verify(carts).save(any(CartItem.class));
    }
    
    @Test
    void addItem_increments_whenExisting() {
        long uid = 1L, pid = 10L;
        var u = user(uid);
        var p = product(pid, "Widget", new BigDecimal("9.99"));
        
        var existing = new CartItem();
        existing.setId(200L);
        existing.setUser(u);
        existing.setProduct(p);
        existing.setQuantity(1);
        
        when(users.findById(uid)).thenReturn(Optional.of(u));
        when(products.findById(pid)).thenReturn(Optional.of(p));
        when(carts.findByUserIdAndProductId(uid, pid)).thenReturn(Optional.of(existing));
        when(carts.save(any(CartItem.class))).thenAnswer(inv -> inv.getArgument(0));
        
        CartItemDto dto = service.addItem(uid, pid, 3);
        
        assertEquals(4, dto.getQuantity());
        assertEquals(new BigDecimal("39.96"), dto.getLineTotal());
        verify(carts).save(existing);
    }
    
    @Test
    void updateItem_enforcesOwnership() {
        long uid = 1L, itemId = 300L;
        var u = user(uid);
        var p = product(10L, "Widget", new BigDecimal("5.00"));
        
        var item = new CartItem();
        item.setId(itemId);
        item.setUser(u);
        item.setProduct(p);
        item.setQuantity(1);
        
        when(carts.findByIdAndUserId(itemId, uid)).thenReturn(Optional.of(item));
        
        CartItemDto dto = service.updateItem(uid, itemId, 7);
        
        assertEquals(7, dto.getQuantity());
        verify(carts, never()).findById(itemId);
    }
    
    @Test
    void deleteItem_enforcesOwnership() {
        long uid = 1L, itemId = 400L;
        when(carts.findByIdAndUserId(itemId, uid)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> service.removeItem(uid, itemId));
        verify(carts, never()).delete(any());
    }
}
