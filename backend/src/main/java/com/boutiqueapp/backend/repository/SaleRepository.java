package com.boutiqueapp.backend.repository;

import com.boutiqueapp.backend.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findByBoutiqueId(Long boutiqueId);

    List<Sale> findByBoutiqueIdAndCreatedAtBetween(Long boutiqueId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT s FROM Sale s WHERE s.boutique.id = :boutiqueId AND s.montantDette > 0")
    List<Sale> findSalesWithDebt(Long boutiqueId);

    @Query("SELECT COUNT(s) FROM Sale s WHERE s.boutique.id = :boutiqueId AND s.createdAt >= :date")
    Long countSalesSince(Long boutiqueId, LocalDateTime date);

    @Query("SELECT SUM(s.montantTotal) FROM Sale s WHERE s.boutique.id = :boutiqueId AND s.createdAt >= :date")
    BigDecimal sumSalesSince(Long boutiqueId, LocalDateTime date);
}