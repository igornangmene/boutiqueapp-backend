package com.boutiqueapp.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoutiqueDTO {
    private Long id;
    private String nom;
    private String adresse;
    private String telephone;
    private Boolean abonnementActif;
    private LocalDateTime dateExpiration;
}