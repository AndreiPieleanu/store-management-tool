package com.example.store.service;

import com.example.store.dto.CreateProductRequest;
import com.example.store.dto.CreateProductResponse;
import com.example.store.dto.ProductResponse;
import com.example.store.dto.ProductUpdateRequest;
import com.example.store.exception.DuplicateSkuException;
import com.example.store.exception.ProductNotFoundException;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
    void addProductShouldThrowExceptionWhenSkuExists() {
        var request = new CreateProductRequest("Wireless Mouse", "SKU-001", new BigDecimal("19.99"), 50, "Electronics");
        when(productRepository.existsBySku("SKU-001")).thenReturn(true);

        DuplicateSkuException duplicateSkuException = assertThrows(DuplicateSkuException.class, () -> {
            productService.createProduct(request);
        });

        assertTrue(duplicateSkuException.getMessage().contains("SKU-001"));
        verify(productRepository, never()).save(any());
    }

    @Test
    void returnProductWhenFoundById() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(dummyProduct()));

        ProductResponse response = productService.findById(1L);

        assertEquals(response.id(),1L);
        assertEquals(response.name(),"Wireless Mouse");
    }

    @Test
    void returnProductWhenFoundBySku() {
        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.of(dummyProduct()));

        ProductResponse response = productService.findBySku("SKU-001");

        assertEquals(response.id(),1L);
        assertEquals(response.sku(),"SKU-001");
        assertEquals(response.name(),"Wireless Mouse");
    }

    @Test
    void throwExceptionWhenProductByIdNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        ProductNotFoundException productNotFoundException = assertThrows(ProductNotFoundException.class, () -> productService.findById(99L));

        assertTrue(productNotFoundException.getMessage().contains("id: 99"));
    }

    @Test
    void throwExceptionWhenProductBySkuNotFound() {
        when(productRepository.findBySku("SKU-123")).thenReturn(Optional.empty());

        ProductNotFoundException productNotFoundException = assertThrows(ProductNotFoundException.class, () -> productService.findBySku("SKU-123"));

        assertTrue(productNotFoundException.getMessage().contains("sku: SKU-123"));
    }

    @Test
    void returnAllProducts() {
        when(productRepository.findAll()).thenReturn(List.of(dummyProduct()));

        List<ProductResponse> responses = productService.findAll();

        assertEquals(responses.size(),1);
        assertEquals(responses.get(0).sku(), "SKU-001");
    }

    @Test
    void deletesExistingProductWhenFound() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        verify(productRepository).deleteById(1L);
    }

    @Test
    void throwExceptionWhenProductDeleteNotFound() {
        when(productRepository.existsById(99L)).thenReturn(false);

        ProductNotFoundException productNotFoundException = assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(99L));

        assertTrue(productNotFoundException.getMessage().contains("id: 99"));
        verify(productRepository, never()).deleteById(any());
    }

    @Test
    void returnEmptyListWhenNameNotProvided() {
        List<ProductResponse> responses1 = productService.searchByName(null);
        List<ProductResponse> responses2 = productService.searchByName("");

        assertTrue(responses1.isEmpty());
        assertTrue(responses2.isEmpty());
    }

    @Test
    void returnNoProductsWhenNameIsNotPresent(){
        when(productRepository.findByNameContainingIgnoreCase("inexistent")).thenReturn(new ArrayList<>());

        List<ProductResponse> products = productService.searchByName("inexistent");

        assertTrue(products.isEmpty());
    }

    @Test
    void returnProductsWhenNameIsPresent(){
        when(productRepository.findByNameContainingIgnoreCase("SKU-001")).thenReturn(List.of(dummyProduct()));

        List<ProductResponse> products = productService.searchByName("SKU-001");

        assertFalse(products.isEmpty());
        assertEquals(products.get(0).sku(), "SKU-001");
    }

    @Test
    void updateProductPriceWhenOnlyPriceProvided() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(dummyProduct()));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        ProductUpdateRequest request = new ProductUpdateRequest(null, new BigDecimal("24.50"), null, null);

        ProductResponse response = productService.updateProduct(1L, request);

        assertEquals(response.price().toPlainString(), "24.50");
        assertEquals(response.name(), "Wireless Mouse");
        assertEquals(response.quantity(),50);
    }

    @Test
    void updatesMultipleProductFieldsAtOnce() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(dummyProduct()));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        ProductUpdateRequest request = new ProductUpdateRequest("Wireless Mouse Pro", null, 75, "Peripherals");

        ProductResponse response = productService.updateProduct(1L, request);

        assertEquals(response.name(),"Wireless Mouse Pro");
        assertEquals(response.quantity(), 75);
        assertEquals(response.category(), "Peripherals");
        assertEquals(response.price().toPlainString(), "19.99"); // unchanged
    }

    @Test
    void skuIsNeverModified() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(dummyProduct()));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        ProductUpdateRequest request = new ProductUpdateRequest("Renamed", null, null, null);

        ProductResponse response = productService.updateProduct(1L, request);

        assertEquals(response.sku(), "SKU-001");
    }

    @Test
    void rejectsNegativePrice() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(dummyProduct()));
        ProductUpdateRequest request = new ProductUpdateRequest(null, new BigDecimal("-5.00"), null, null);

        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, () -> productService.updateProduct(1L, request));

        assertNotNull(illegalArgumentException);
        verify(productRepository, never()).save(any());
    }

    @Test
    void rejectsNegativeQuantity() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(dummyProduct()));
        ProductUpdateRequest request = new ProductUpdateRequest(null, null, -10, null);

        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, () -> productService.updateProduct(1L, request));

        assertNotNull(illegalArgumentException);
        verify(productRepository, never()).save(any());
    }

    @Test
    void rejectsEmptyUpdate() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(dummyProduct()));
        ProductUpdateRequest request = new ProductUpdateRequest(null, null, null, null);

        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, () -> productService.updateProduct(1L, request));

        assertNotNull(illegalArgumentException);
        verify(productRepository, never()).save(any());
    }

    @Test
    void throwsWhenProductMissing() {
        when(productRepository.findById(42L)).thenReturn(Optional.empty());
        ProductUpdateRequest request = new ProductUpdateRequest(null, new BigDecimal("9.99"), null, null);

        ProductNotFoundException productNotFoundException = assertThrows(ProductNotFoundException.class, () -> productService.updateProduct(42L, request));

        assertNotNull(productNotFoundException);
        verify(productRepository, never()).save(any());
    }
}