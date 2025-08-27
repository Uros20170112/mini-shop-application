package com.example.minishop.auth.dto;

import java.math.BigDecimal;

public class CartItemDto {
    private Long id;
    private Long productId;
    private String name;
    private BigDecimal price;
    private int quantity;
    private BigDecimal lineTotal;
    
    public CartItemDto() {}
    public CartItemDto(Long id, Long productId, String name, BigDecimal price, int quantity) {
        this.id = id;
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.lineTotal = price.multiply(BigDecimal.valueOf(quantity));
    }
    
    // getters/setters
    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public BigDecimal getLineTotal() { return lineTotal; }
    public void setId(Long id) { this.id = id; }
    public void setProductId(Long productId) { this.productId = productId; }
    public void setName(String name) { this.name = name; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
}
