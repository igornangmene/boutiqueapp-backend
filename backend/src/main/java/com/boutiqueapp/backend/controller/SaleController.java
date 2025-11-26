package com.boutiqueapp.backend.controller;

import com.boutiqueapp.backend.dto.SaleDTO;
import com.boutiqueapp.backend.service.SaleService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    public ResponseEntity<SaleDTO> createSale(@Valid @RequestBody SaleDTO saleDTO) {
        try {
            SaleDTO created = saleService.createSale(saleDTO);
            return ResponseEntity.ok(created);
        } catch (JsonProcessingException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{boutiqueId}")
    public ResponseEntity<List<SaleDTO>> getAllSales(@PathVariable Long boutiqueId) {
        List<SaleDTO> sales = saleService.getAllSales(boutiqueId);
        return ResponseEntity.ok(sales);
    }

    @GetMapping("/stats/{boutiqueId}")
    public ResponseEntity<Map<String, Object>> getSalesStats(@PathVariable Long boutiqueId) {
        Map<String, Object> stats = saleService.getSalesStats(boutiqueId);
        return ResponseEntity.ok(stats);
    }
    @PostMapping("/pay-debt/{id}")
    public ResponseEntity<SaleDTO> payDebt(
            @PathVariable Long id,
            @RequestBody Map<String, BigDecimal> payload) {
        try {
            BigDecimal montant = payload.get("montant");
            SaleDTO updated = saleService.payDebt(id, montant);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}