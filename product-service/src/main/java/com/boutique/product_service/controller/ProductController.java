package com.boutique.product_service.controller;

import com.boutique.product_service.dto.CreateProductRequest;
import com.boutique.product_service.dto.ProductResponse;
import com.boutique.product_service.dto.StockOperationRequest;
import com.boutique.product_service.dto.StockResponse;
import com.boutique.product_service.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/api/products")
    public List<ProductResponse> getAll() {
        return productService.listerProduits();
    }

    @GetMapping("/api/products/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return productService.obtenirProduit(id);
    }

    @PostMapping("/api/products")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse created = productService.creerProduit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/api/products/{id}/reserve")
    public StockResponse reserve(@PathVariable Long id, @Valid @RequestBody StockOperationRequest request) {
        return productService.reserverStock(id, request.quantite());
    }

    @PostMapping("/api/products/{id}/release")
    public StockResponse release(@PathVariable Long id, @Valid @RequestBody StockOperationRequest request) {
        return productService.libererStock(id, request.quantite());
    }
}