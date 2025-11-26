package com.boutiqueapp.backend.service;

import com.boutiqueapp.backend.dto.ProductDTO;
import com.boutiqueapp.backend.entity.Boutique;
import com.boutiqueapp.backend.entity.Product;
import com.boutiqueapp.backend.repository.BoutiqueRepository;
import com.boutiqueapp.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final BoutiqueRepository boutiqueRepository;

    public List<ProductDTO> getAllProducts(Long boutiqueId) {
        return productRepository.findByBoutiqueId(boutiqueId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));
        return convertToDTO(product);
    }

    @Transactional
    public ProductDTO createProduct(ProductDTO productDTO) {
        Boutique boutique = boutiqueRepository.findById(productDTO.getBoutiqueId())
                .orElseThrow(() -> new RuntimeException("Boutique non trouvée"));

        Product product = new Product();
        product.setNom(productDTO.getNom());
        product.setPrix(productDTO.getPrix());
        product.setStock(productDTO.getStock());
        product.setStockMin(productDTO.getStockMin() != null ? productDTO.getStockMin() : 10);
        product.setCategorie(productDTO.getCategorie());
        product.setBoutique(boutique);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        product = productRepository.save(product);
        return convertToDTO(product);
    }

    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        product.setNom(productDTO.getNom());
        product.setPrix(productDTO.getPrix());
        product.setStock(productDTO.getStock());
        product.setStockMin(productDTO.getStockMin());
        product.setCategorie(productDTO.getCategorie());
        product.setUpdatedAt(LocalDateTime.now());

        product = productRepository.save(product);
        return convertToDTO(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Produit non trouvé");
        }
        productRepository.deleteById(id);
    }

    public List<ProductDTO> getLowStockProducts(Long boutiqueId) {
        return productRepository.findLowStockProducts(boutiqueId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> searchProducts(Long boutiqueId, String searchTerm) {
        return productRepository.findByBoutiqueIdAndNomContainingIgnoreCase(boutiqueId, searchTerm)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setNom(product.getNom());
        dto.setPrix(product.getPrix());
        dto.setStock(product.getStock());
        dto.setStockMin(product.getStockMin());
        dto.setCategorie(product.getCategorie());
        dto.setBoutiqueId(product.getBoutique().getId());
        return dto;
    }
}