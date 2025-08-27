package com.example.minishop.util;

import com.example.minishop.models.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecifications {
    public static Specification<Product> matchesFilter(ProductFilter f) {
        return Specification.<Product>unrestricted()
                .and(likeQ(f.getQ()))
                .and(eqCategory(f.getCategory()))
                .and(priceGte(f.getMinPrice()))
                .and(priceLte(f.getMaxPrice()))
                .and(inStock(f.getInStock()));
    }
    
    private static Specification<Product> likeQ(String q) {
        if (q == null || q.isBlank()) return null;
        var like = "%" + q.trim().toLowerCase() + "%";
        return (root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), like),
                cb.like(cb.lower(root.get("description")), like)
        );
    }
    
    private static Specification<Product> eqCategory(String category) {
        if (category == null || category.isBlank()) return null;
        return (root, cq, cb) -> cb.equal(cb.lower(root.get("category")), category.toLowerCase());
    }
    
    private static Specification<Product> priceGte(BigDecimal min) {
        if (min == null) return null;
        return (root, cq, cb) -> cb.greaterThanOrEqualTo(root.get("price"), min);
    }
    
    private static Specification<Product> priceLte(BigDecimal max) {
        if (max == null) return null;
        return (root, cq, cb) -> cb.lessThanOrEqualTo(root.get("price"), max);
    }
    
    private static Specification<Product> inStock(Boolean inStock) {
        if (inStock == null) return null;
        if (inStock) return (r, cq, cb) -> cb.greaterThan(r.get("stock"), 0);
        return (r, cq, cb) -> cb.equal(r.get("stock"), 0);
    }
}
