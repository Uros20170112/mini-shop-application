package com.example.minishop.controller;

import com.example.minishop.controller.ProductController;
import com.example.minishop.models.Product;
import com.example.minishop.service.ProductService;
import com.example.minishop.web.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {
    
    @Autowired private MockMvc mvc;
    
    @MockitoBean
    private ProductService service;
    
    @Test
    void list_ok() throws Exception {
        var p = Product.builder().id(1L).name("Widget A").price(new BigDecimal("9.99")).stock(5).build();
        var page = new PageImpl<>(List.of(p), PageRequest.of(0, 10), 1);
        Mockito.when(service.findAll(Mockito.any(), Mockito.any())).thenReturn(page);
        
        mvc.perform(get("/api/products")
                        .param("page","0").param("size","10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Widget A"));
    }
    
    @Test
    void getById_notFound() throws Exception {
        Mockito.when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Product 99 not found"));
        
        mvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound());
    }
}
