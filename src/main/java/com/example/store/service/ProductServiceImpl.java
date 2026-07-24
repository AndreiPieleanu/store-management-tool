package com.example.store.service;

import com.example.store.converter.ProductConverter;
import com.example.store.dto.CreateProductRequest;
import com.example.store.dto.CreateProductResponse;
import com.example.store.dto.ProductResponse;
import com.example.store.dto.ProductUpdateRequest;
import com.example.store.exception.DuplicateSkuException;
import com.example.store.exception.ProductNotFoundException;
import com.example.store.model.Product;
import com.example.store.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService{
    private final ProductRepository productRepository;

    @Override
    public CreateProductResponse createProduct(CreateProductRequest request) {
        if (productRepository.existsBySku(request.sku())) {
            throw new DuplicateSkuException(request.sku());
        }

        var product = Product.builder()
                .name(request.name())
                .sku(request.sku())
                .price(request.price())
                .quantity(request.quantity())
                .category(request.category())
                .build();

        var saved = productRepository.save(product);

        return ProductConverter.convertToCreateProductResponse(saved);
    }

    @Override
    public ProductResponse findById(Long id) {
        return productRepository.findById(id)
                .map(ProductConverter::convertToProductResponse)
                .orElseThrow(() -> ProductNotFoundException.byId(id));
    }

    @Override
    public ProductResponse findBySku(String sku) {
        return productRepository.findBySku(sku)
                .map(ProductConverter::convertToProductResponse)
                .orElseThrow(() -> ProductNotFoundException.bySku(sku));
    }

    @Override
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream()
                .map(ProductConverter::convertToProductResponse)
                .toList();
    }

    @Override
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw ProductNotFoundException.byId(id);
        }
        productRepository.deleteById(id);
    }

    @Override
    public List<ProductResponse> searchByName(String name) {
        List<ProductResponse> products;
        if(name == null || name.isBlank()){
            products = productRepository.findAll().stream().map(ProductConverter::convertToProductResponse).toList();
        } else {
            products = productRepository.findByNameContainingIgnoreCase(name).stream().map(ProductConverter::convertToProductResponse).toList();
        }
        return products;
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request){
        var product = productRepository.findById(id)
                .orElseThrow(() -> ProductNotFoundException.byId(id));

        boolean changed = false;

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new IllegalArgumentException("name must not be blank");
            }
            product.setName(request.name());
            changed = true;
        }

        if (request.price() != null) {
            if (request.price().signum() < 0) {
                throw new IllegalArgumentException("price must not be negative");
            }
            product.setPrice(request.price());
            changed = true;
        }

        if (request.quantity() != null) {
            if (request.quantity() < 0) {
                throw new IllegalArgumentException("quantity must not be negative");
            }
            product.setQuantity(request.quantity());
            changed = true;
        }

        if (request.category() != null) {
            product.setCategory(request.category());
            changed = true;
        }

        if (!changed) {
            throw new IllegalArgumentException("At least one field (name, price, quantity, category) must be provided");
        }

        var saved = productRepository.save(product);
        return ProductConverter.convertToProductResponse(saved);
    }
}
