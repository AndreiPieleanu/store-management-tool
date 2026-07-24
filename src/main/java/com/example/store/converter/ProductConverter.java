package com.example.store.converter;

import com.example.store.dto.CreateProductResponse;
import com.example.store.model.Product;

public class ProductConverter {
    public static CreateProductResponse fromEntity(Product product) {
        return new CreateProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getPrice(),
                product.getQuantity(),
                product.getCategory(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
