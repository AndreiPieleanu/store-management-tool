package com.example.store.controller;

import com.example.store.dto.*;
import com.example.store.service.ProductService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@AllArgsConstructor
@Slf4j
public class ProductController {
    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CreateProductResponse> addProduct(@RequestBody CreateProductRequest request){
        log.info("POST /api/products - creating product sku='{}'", request.sku());
        var response = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ProductResponse> findById(@PathVariable Long id) {
        log.info("GET /api/products/{} - search product id", id);
        return ResponseEntity.ok(productService.findById(id));
    }

    @GetMapping("/sku/{sku}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ProductResponse> findBySku(@PathVariable String sku) {
        log.info("GET /api/products/sku/{} - search product sku", sku);
        return ResponseEntity.ok(productService.findBySku(sku));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<ProductResponse>> findAll() {
        log.info("GET /api/products - get all products");
        return ResponseEntity.ok(productService.findAll());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("DELETE /api/products/{}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<ProductResponse>> findProductsByFilters(
            @RequestParam(required = false) String name) {
        log.info("GET /api/products/search - search products by filter: {}", name);
        return ResponseEntity.ok(productService.searchByName(name));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,
                                                         @RequestBody ProductUpdateRequest request){
        log.info("PATCH /api/products/{} - partial update request", id);
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }
}
