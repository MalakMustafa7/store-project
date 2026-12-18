package com.example.store.controller;

import com.example.store.dto.ProductRequest;
import com.example.store.dto.ProductResponse;
import com.example.store.dto.QuantityRequest;
import com.example.store.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping("/api/products")
    public ResponseEntity<List<ProductResponse>> getAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/api/products/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @PostMapping("/api/products")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                                .body(productService.create(request));
    }

    @PutMapping("/api/products/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @DeleteMapping("/api/products/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/categories/{id}/products")
    public ResponseEntity<List<ProductResponse>> getByCategory(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findByCategory(id));
    }

    @GetMapping("/api/suppliers/{id}/products")
    public ResponseEntity<List<ProductResponse>> getBySupplier(@PathVariable Long id) {
        return ResponseEntity.ok( productService.findBySupplier(id));
    }

    @PostMapping("/api/products/{id}/sell")
    public ProductResponse sell(@PathVariable Long id, @Valid @RequestBody QuantityRequest request) {
        return productService.sell(id, request.quantity());
    }

    @PostMapping("/api/products/{id}/restock")
    public ProductResponse restock(@PathVariable Long id, @Valid @RequestBody QuantityRequest request) {
        return productService.restock(id, request.quantity());
    }
}
