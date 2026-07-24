package com.example.store.service;

import com.example.store.dto.CreateProductRequest;
import com.example.store.dto.CreateProductResponse;
import com.example.store.exception.DuplicateSkuException;
import com.example.store.model.Product;
import com.example.store.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    private ProductServiceImpl productService;

    private Product dummyProduct() {
        return Product.builder()
                .id(1L)
                .name("Wireless Mouse")
                .sku("SKU-001")
                .price(new BigDecimal("19.99"))
                .quantity(50)
                .category("Electronics")
                .createdAt(Instant.parse("2026-01-01T00:00:00Z"))
                .updatedAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();
    }

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository);
    }

    @Test
    void addProductWhenSkuIsUnique() {
        var request = new CreateProductRequest("Wireless Mouse", "SKU-001", new BigDecimal("19.99"), 50, "Electronics");
        when(productRepository.existsBySku("SKU-001")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(dummyProduct());

        CreateProductResponse response = productService.createProduct(request);

        assertEquals(1L, response.id());
        assertEquals("SKU-001", response.sku());
        assertEquals(new BigDecimal("19.99"), response.price());

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());

        Product saved = captor.getValue();
        assertEquals("Wireless Mouse", saved.getName());
        assertEquals(50, saved.getQuantity());
    }

    @Test
    void rejectsDuplicateSku() {
        var request = new CreateProductRequest("Wireless Mouse", "SKU-001", new BigDecimal("19.99"), 50, "Electronics");
        when(productRepository.existsBySku("SKU-001")).thenReturn(true);

        DuplicateSkuException duplicateSkuException = assertThrows(DuplicateSkuException.class, () -> {
            productService.createProduct(request);
        });

        assertTrue(duplicateSkuException.getMessage().contains("SKU-001"));
        verify(productRepository, never()).save(any());
    }
}