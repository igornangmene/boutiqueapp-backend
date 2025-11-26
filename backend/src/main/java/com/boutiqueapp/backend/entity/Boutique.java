package com.boutiqueapp.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "boutiques")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Boutique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    private String adresse;

    private String telephone;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "abonnement_actif")
    private Boolean abonnementActif = true;

    @Column(name = "date_expiration")
    private LocalDateTime dateExpiration;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}