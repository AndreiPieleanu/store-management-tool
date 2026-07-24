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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService{
    private final ProductRepository productRepository;

    @Override
    public CreateProductResponse createProduct(CreateProductRequest request) {
        log.info("Trying to add product with sku='{}'", request.sku());
        if (productRepository.existsBySku(request.sku())) {
            log.warn("Warning: sku='{}' already exists", request.sku());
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
        log.info("Product created: id={}, sku='{}'", saved.getId(), saved.getSku());
        return ProductConverter.convertToCreateProductResponse(saved);
    }

    @Override
    public ProductResponse findById(Long id) {
        log.debug("Finding product with id={}", id);
        return productRepository.findById(id)
                .map(ProductConverter::convertToProductResponse)
                .orElseThrow(() -> ProductNotFoundException.byId(id));
    }

    @Override
    public ProductResponse findBySku(String sku) {
        log.debug("Finding product with sku={}", sku);
        return productRepository.findBySku(sku)
                .map(ProductConverter::convertToProductResponse)
                .orElseThrow(() -> ProductNotFoundException.bySku(sku));
    }

    @Override
    public List<ProductResponse> findAll() {
        log.debug("Fetching all products");
        return productRepository.findAll().stream()
                .map(ProductConverter::convertToProductResponse)
                .toList();
    }

    @Override
    public void deleteProduct(Long id) {
        log.info("Trying to delete product with id");
        if (!productRepository.existsById(id)) {
            throw ProductNotFoundException.byId(id);
        }
        productRepository.deleteById(id);
        log.info("Product with id {} deleted", id);
    }

    @Override
    public List<ProductResponse> searchByName(String name) {
        List<ProductResponse> products;
        if(name == null || name.isBlank()){
            log.info("Name is empty/not present");
            products = productRepository.findAll().stream().map(ProductConverter::convertToProductResponse).toList();
        } else {
            log.info("Retrieve products with name={}", name);
            products = productRepository.findByNameContainingIgnoreCase(name).stream().map(ProductConverter::convertToProductResponse).toList();
        }
        return products;
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request){
        log.info("Attempting to update product id={}", id);
        var product = productRepository.findById(id)
                .orElseThrow(() -> ProductNotFoundException.byId(id));

        boolean changed = false;

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new IllegalArgumentException("name must not be blank");
            }
            log.debug("Name for product id {} updated: {} -> {}", id, product.getName(), request.name());
            product.setName(request.name());
            changed = true;
        }

        if (request.price() != null) {
            if (request.price().signum() < 0) {
                throw new IllegalArgumentException("price must not be negative");
            }
            log.debug("Price for product id {} updated: {} -> {}", id, product.getPrice(), request.price());
            product.setPrice(request.price());
            changed = true;
        }

        if (request.quantity() != null) {
            if (request.quantity() < 0) {
                throw new IllegalArgumentException("quantity must not be negative");
            }
            log.debug("Quantity for product id {} updated: {} -> {}", id, product.getQuantity(), request.quantity());
            product.setQuantity(request.quantity());
            changed = true;
        }

        if (request.category() != null) {
            log.debug("Category for product id {} updated: {} -> {}", id, product.getCategory(), request.category());
            product.setCategory(request.category());
            changed = true;
        }

        if (!changed) {
            log.warn("Update requested for product id={} but no fields were provided", id);
            throw new IllegalArgumentException("At least one field (name, price, quantity, category) must be provided");
        }

        var saved = productRepository.save(product);
        log.info("Product id={} updated", id);
        return ProductConverter.convertToProductResponse(saved);
    }
}
