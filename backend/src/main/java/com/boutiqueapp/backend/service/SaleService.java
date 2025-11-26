package com.boutiqueapp.backend.service;

import com.boutiqueapp.backend.dto.SaleDTO;
import com.boutiqueapp.backend.dto.SaleItemDTO;
import com.boutiqueapp.backend.entity.Boutique;
import com.boutiqueapp.backend.entity.Product;
import com.boutiqueapp.backend.entity.Sale;
import com.boutiqueapp.backend.entity.User;
import com.boutiqueapp.backend.repository.BoutiqueRepository;
import com.boutiqueapp.backend.repository.ProductRepository;
import com.boutiqueapp.backend.repository.SaleRepository;
import com.boutiqueapp.backend.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final BoutiqueRepository boutiqueRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public SaleDTO createSale(SaleDTO saleDTO) throws JsonProcessingException {
        // Récupérer l'utilisateur connecté
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Récupérer la boutique
        Boutique boutique = boutiqueRepository.findById(saleDTO.getBoutiqueId())
                .orElseThrow(() -> new RuntimeException("Boutique non trouvée"));

        // Calculer le montant total
        BigDecimal montantTotal = BigDecimal.ZERO;
        for (SaleItemDTO item : saleDTO.getItems()) {
            BigDecimal itemTotal = item.getPrix().multiply(BigDecimal.valueOf(item.getQuantite()));
            montantTotal = montantTotal.add(itemTotal);
        }

        // Calculer la dette
        BigDecimal montantDette = montantTotal.subtract(saleDTO.getMontantPaye());

        // Déterminer le statut
        Sale.Statut statut;
        if (montantDette.compareTo(BigDecimal.ZERO) == 0) {
            statut = Sale.Statut.PAYEE;
        } else if (saleDTO.getMontantPaye().compareTo(BigDecimal.ZERO) > 0) {
            statut = Sale.Statut.DETTE_PARTIELLE;
        } else {
            statut = Sale.Statut.DETTE_TOTALE;
        }

        // Générer le numéro de vente
        String numero = generateSaleNumber();

        // Créer la vente
        Sale sale = new Sale();
        sale.setNumero(numero);
        sale.setBoutique(boutique);
        sale.setClientNom(saleDTO.getClientNom() != null ? saleDTO.getClientNom() : "Client Cash");
        sale.setItems(objectMapper.writeValueAsString(saleDTO.getItems()));
        sale.setMontantTotal(montantTotal);
        sale.setMontantPaye(saleDTO.getMontantPaye());
        sale.setMontantDette(montantDette);
        sale.setStatut(statut);
        sale.setUser(user);
        sale.setCreatedAt(LocalDateTime.now());

        sale = saleRepository.save(sale);

        // Mettre à jour le stock des produits
        for (SaleItemDTO item : saleDTO.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé: " + item.getProductId()));

            if (product.getStock() < item.getQuantite()) {
                throw new RuntimeException("Stock insuffisant pour: " + product.getNom());
            }

            product.setStock(product.getStock() - item.getQuantite());
            product.setUpdatedAt(LocalDateTime.now());
            productRepository.save(product);
        }

        return convertToDTO(sale);
    }

    public List<SaleDTO> getAllSales(Long boutiqueId) {
        return saleRepository.findByBoutiqueId(boutiqueId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getSalesStats(Long boutiqueId) {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        Map<String, Object> stats = new HashMap<>();

        // Ventes du jour
        Long nombreVentesJour = saleRepository.countSalesSince(boutiqueId, startOfDay);
        BigDecimal montantVentesJour = saleRepository.sumSalesSince(boutiqueId, startOfDay);

        Map<String, Object> ventesJour = new HashMap<>();
        ventesJour.put("nombre", nombreVentesJour != null ? nombreVentesJour : 0);
        ventesJour.put("montant", montantVentesJour != null ? montantVentesJour : BigDecimal.ZERO);
        stats.put("ventesJour", ventesJour);

        // Ventes du mois
        Long nombreVentesMois = saleRepository.countSalesSince(boutiqueId, startOfMonth);
        BigDecimal montantVentesMois = saleRepository.sumSalesSince(boutiqueId, startOfMonth);

        Map<String, Object> ventesMois = new HashMap<>();
        ventesMois.put("nombre", nombreVentesMois != null ? nombreVentesMois : 0);
        ventesMois.put("montant", montantVentesMois != null ? montantVentesMois : BigDecimal.ZERO);
        stats.put("ventesMois", ventesMois);

        // Dettes
        List<Sale> salesWithDebt = saleRepository.findSalesWithDebt(boutiqueId);
        BigDecimal totalDettes = salesWithDebt.stream()
                .map(Sale::getMontantDette)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> dettes = new HashMap<>();
        dettes.put("nombre", salesWithDebt.size());
        dettes.put("montant", totalDettes);
        stats.put("dettes", dettes);

        return stats;
    }

    private String generateSaleNumber() {
        LocalDateTime now = LocalDateTime.now();
        String dateStr = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long count = saleRepository.count() + 1;
        return "V" + dateStr + String.format("%04d", count);
    }

    private SaleDTO convertToDTO(Sale sale) {
        SaleDTO dto = new SaleDTO();
        dto.setId(sale.getId());
        dto.setNumero(sale.getNumero());
        dto.setBoutiqueId(sale.getBoutique().getId());
        dto.setClientNom(sale.getClientNom());

        // Convertir les items JSON en liste
        try {
            List<SaleItemDTO> items = objectMapper.readValue(
                    sale.getItems(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, SaleItemDTO.class)
            );
            dto.setItems(items);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erreur lors de la conversion des items", e);
        }

        dto.setMontantTotal(sale.getMontantTotal());
        dto.setMontantPaye(sale.getMontantPaye());
        dto.setMontantDette(sale.getMontantDette());
        dto.setStatut(sale.getStatut().name());

        return dto;
    }




    @Transactional
    public SaleDTO payDebt(Long saleId, BigDecimal montant) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new RuntimeException("Vente non trouvée"));

        BigDecimal nouveauMontantPaye = sale.getMontantPaye().add(montant);
        BigDecimal nouvelleDette = sale.getMontantTotal().subtract(nouveauMontantPaye);

        Sale.Statut nouveauStatut;
        if (nouvelleDette.compareTo(BigDecimal.ZERO) == 0) {
            nouveauStatut = Sale.Statut.PAYEE;
        } else {
            nouveauStatut = Sale.Statut.DETTE_PARTIELLE;
        }

        sale.setMontantPaye(nouveauMontantPaye);
        sale.setMontantDette(nouvelleDette);
        sale.setStatut(nouveauStatut);

        sale = saleRepository.save(sale);

        return convertToDTO(sale);
    }


    }


