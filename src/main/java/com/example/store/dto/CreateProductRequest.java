package com.example.store.dto;

import java.math.BigDecimal;

public record CreateProductRequest(String name, String sku, BigDecimal price, Integer quantity, String category) {
}
