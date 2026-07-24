package com.example.store.service;

import com.example.store.dto.CreateProductRequest;
import com.example.store.dto.CreateProductResponse;

public interface ProductService {
    CreateProductResponse createProduct(CreateProductRequest request);
}
