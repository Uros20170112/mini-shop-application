package com.example.minishop.service;

import com.example.minishop.models.Product;
import com.example.minishop.util.ProductFilter;
import com.example.minishop.util.ProductSpecifications;
import com.example.minishop.repository.ProductRepository;
import com.example.minishop.web.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repo;
    
//    public ProductService(ProductRepository repo) {
//        this.repo = repo;
//    }
    
    public Page<Product> findAll(ProductFilter filter, Pageable pageable) {
        Specification<Product> spec = ProductSpecifications.matchesFilter(filter);
        return repo.findAll(spec, pageable);
    }
    
    public Product findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
    }
}
