package com.example.minishop.service;

import com.example.minishop.models.Product;
import com.example.minishop.repository.ProductRepository;
import com.example.minishop.util.ProductFilter;
import com.example.minishop.web.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    
    @Mock private ProductRepository repo;
    @InjectMocks private ProductService service;
    
    @Test
    void findAll_returnsPagedResults() {
        var filter = new ProductFilter();
        filter.setQ("widget");
        var pageable = PageRequest.of(0, 10, Sort.by("name"));
        
        when(repo.findAll(Mockito.<Specification<Product>>any(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(new Product())));
        
        var page = service.findAll(filter, pageable);
        
        assertEquals(1, page.getTotalElements());
        verify(repo).findAll(Mockito.<Specification<Product>>any(), eq(pageable));
    }
    
    @Test
    void findById_found() {
        var p = new Product();
        p.setId(1L);
        p.setName("A");
        p.setPrice(new BigDecimal("9.99"));
        p.setStock(1);
        
        when(repo.findById(1L)).thenReturn(Optional.of(p));
        
        var result = service.findById(1L);
        
        assertEquals(1L, result.getId());
    }
    
    @Test
    void findById_notFound_throws() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }
}
