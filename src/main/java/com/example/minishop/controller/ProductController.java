package com.example.minishop.controller;

import com.example.minishop.models.Product;
import com.example.minishop.util.ProductFilter;
import com.example.minishop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Validated
@Tag(name = "Products")
public class ProductController {
    
    private final ProductService service;
    
//    public ProductController(ProductService service) {   // constructor injection
//        this.service = service;
//    }
    
    @GetMapping
    @Operation(summary = "List products with pagination, sorting, and filtering")
    public Page<Product> list(
            @ParameterObject @Valid ProductFilter filter,
            @ParameterObject Pageable pageable
    ) {
        Pageable effective = pageable == null || pageable.getSort().isUnsorted()
                ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("name").ascending())
                : pageable;
        return service.findAll(filter, effective);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get a single product by id")
    public Product getById(@PathVariable @Min(1) Long id) {
        return service.findById(id);
    }
}
