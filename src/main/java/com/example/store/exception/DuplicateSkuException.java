package com.example.store.exception;

/**
 * Thrown when attempting to create a product with a SKU that already exists.
 */
public class DuplicateSkuException extends RuntimeException {

    public DuplicateSkuException(String sku) {
        super("A product with sku '" + sku + "' already exists");
    }
}
