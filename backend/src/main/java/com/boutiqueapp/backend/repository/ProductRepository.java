package com.boutiqueapp.backend.repository;

import com.boutiqueapp.backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByBoutiqueId(Long boutiqueId);

    @Query("SELECT p FROM Product p WHERE p.boutique.id = :boutiqueId AND p.stock < p.stockMin")
    List<Product> findLowStockProducts(Long boutiqueId);

    List<Product> findByBoutiqueIdAndNomContainingIgnoreCase(Long boutiqueId, String nom);
}