package com.boutiqueapp.backend.controller;

import com.boutiqueapp.backend.dto.ProductDTO;
import com.boutiqueapp.backend.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/{boutiqueId}")
    public ResponseEntity<List<ProductDTO>> getAllProducts(@PathVariable Long boutiqueId) {
        List<ProductDTO> products = productService.getAllProducts(boutiqueId);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/detail/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        ProductDTO created = productService.createProduct(productDTO);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {
        ProductDTO updated = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/alerts/{boutiqueId}")
    public ResponseEntity<List<ProductDTO>> getLowStockProducts(@PathVariable Long boutiqueId) {
        List<ProductDTO> products = productService.getLowStockProducts(boutiqueId);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/search/{boutiqueId}")
    public ResponseEntity<List<ProductDTO>> searchProducts(
            @PathVariable Long boutiqueId,
            @RequestParam String term) {
        List<ProductDTO> products = productService.searchProducts(boutiqueId, term);
        return ResponseEntity.ok(products);
    }
}