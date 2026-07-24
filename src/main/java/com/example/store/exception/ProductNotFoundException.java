package com.example.store.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }

    public static ProductNotFoundException byId(Long id) {
        return new ProductNotFoundException("Product not found with id: " + id);
    }

    public static ProductNotFoundException bySku(String sku) {
        return new ProductNotFoundException("Product not found with sku: " + sku);
    }
}
