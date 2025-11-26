package com.boutiqueapp.backend.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleDTO {
    private Long id;
    private String numero;

    @NotNull(message = "L'ID de la boutique est obligatoire")
    private Long boutiqueId;

    private String clientNom;

    @NotEmpty(message = "La vente doit contenir au moins un produit")
    private List<SaleItemDTO> items;

    private BigDecimal montantTotal;

    @NotNull(message = "Le montant payé est obligatoire")
    private BigDecimal montantPaye;

    private BigDecimal montantDette;
    private String statut;
}