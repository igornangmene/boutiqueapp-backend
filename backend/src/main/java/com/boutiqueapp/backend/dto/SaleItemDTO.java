package com.boutiqueapp.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleItemDTO {
    private Long productId;
    private String nom;
    private BigDecimal prix;
    private Integer quantite;
}
