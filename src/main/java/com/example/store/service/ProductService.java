package com.example.store.service;

import com.example.store.dto.CreateProductRequest;
import com.example.store.dto.CreateProductResponse;
import com.example.store.dto.ProductResponse;
import com.example.store.dto.ProductUpdateRequest;

import java.util.List;

public interface ProductService {
    CreateProductResponse createProduct(CreateProductRequest request);

    ProductResponse findById(Long id);

    ProductResponse findBySku(String sku);

    List<ProductResponse> findAll();

    void deleteProduct(Long id);

    List<ProductResponse> searchByName(String name);

    ProductResponse updateProduct(Long id, ProductUpdateRequest request);
}
