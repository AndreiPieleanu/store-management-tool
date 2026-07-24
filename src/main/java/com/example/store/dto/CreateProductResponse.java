package com.example.store.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateProductResponse(Long id,
                                    String name,
                                    String sku,
                                    BigDecimal price,
                                    Integer quantity,
                                    String category,
                                    Instant createdAt,
                                    Instant updatedAt) {

}
