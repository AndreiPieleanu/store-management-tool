package com.example.store.dto;

import java.math.BigDecimal;

public record ProductUpdateRequest(String name, BigDecimal price, Integer quantity, String category) {
}
