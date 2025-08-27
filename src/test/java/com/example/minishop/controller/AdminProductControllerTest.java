package com.example.minishop.controller;

import com.example.minishop.config.SecurityConfig;
import com.example.minishop.models.Product;
import com.example.minishop.repository.ProductRepository;
import com.example.minishop.security.JwtAuthFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminProductController.class)
@Import(SecurityConfig.class)
class AdminProductControllerTest {
    
    @Autowired private MockMvc mvc;
    
    @MockitoBean private JwtAuthFilter jwtAuthFilter;
    @MockitoBean private ProductRepository productRepository;
    
    private static String productJson() {
        return """
            {
              "name": "New Widget",
              "description": "Shiny",
              "category": "widgets",
              "price": 9.99,
              "stock": 5
            }
            """;
    }
    
    @Test
    void create_noToken_returns401() throws Exception {
        mvc.perform(post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson()))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    @WithMockUser(roles = "USER")
    void create_userRole_returns403() throws Exception {
        mvc.perform(post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson()))
                .andExpect(status().isForbidden());
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void create_adminRole_returns201() throws Exception {
        var saved = new Product();
        saved.setId(123L);
        saved.setName("New Widget");
        saved.setPrice(new java.math.BigDecimal("9.99"));
        saved.setStock(5);
        when(productRepository.save(any(Product.class))).thenReturn(saved);
        
        mvc.perform(post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Widget"));
    }
}
