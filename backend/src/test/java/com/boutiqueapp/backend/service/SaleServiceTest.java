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
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BoutiqueRepository boutiqueRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SaleService saleService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        saleService = new SaleService(saleRepository, productRepository, boutiqueRepository, userRepository, objectMapper);

        // Simuler un utilisateur connecté
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("test@example.com", null)
        );
    }

    @Test
    void testCreateSale_Success() throws Exception {

        // -------- Data préparation --------
        Long boutiqueId = 1L;

        User mockUser = new User();
        mockUser.setId(10L);
        mockUser.setEmail("test@example.com");

        Boutique boutique = new Boutique();
        boutique.setId(boutiqueId);

        Product product = new Product();
        product.setId(1L);
        product.setNom("Produit 1");
        product.setStock(50);
        product.setPrix(BigDecimal.valueOf(100));

        // DTO entré
        SaleItemDTO item = new SaleItemDTO();
        item.setProductId(1L);
        item.setQuantite(2);
        item.setPrix(BigDecimal.valueOf(100));

        SaleDTO saleDTO = new SaleDTO();
        saleDTO.setBoutiqueId(boutiqueId);
        saleDTO.setMontantPaye(BigDecimal.valueOf(150));
        saleDTO.setItems(List.of(item));

        // -------- Mock des dépendances --------
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(mockUser));
        when(boutiqueRepository.findById(boutiqueId)).thenReturn(Optional.of(boutique));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(saleRepository.count()).thenReturn(0L);

        // Simulation : save retourne la vente stockée
        Sale savedSale = new Sale();
        savedSale.setId(1L);
        savedSale.setNumero("V202501010001");
        savedSale.setBoutique(boutique);
        savedSale.setClientNom("Client Cash");
        savedSale.setItems(objectMapper.writeValueAsString(List.of(item)));
        savedSale.setMontantTotal(BigDecimal.valueOf(200));
        savedSale.setMontantPaye(BigDecimal.valueOf(150));
        savedSale.setMontantDette(BigDecimal.valueOf(50));
        savedSale.setStatut(Sale.Statut.DETTE_PARTIELLE);
        savedSale.setUser(mockUser);
        savedSale.setCreatedAt(LocalDateTime.now());

        when(saleRepository.save(any(Sale.class))).thenReturn(savedSale);

        // -------- EXECUTION --------
        SaleDTO result = saleService.createSale(saleDTO);

        // -------- Vérifications --------

        // Vérifier montants
        assertEquals(BigDecimal.valueOf(200), result.getMontantTotal());
        assertEquals(BigDecimal.valueOf(150), result.getMontantPaye());
        assertEquals(BigDecimal.valueOf(50), result.getMontantDette());

        // Vérifier statut
        assertEquals("DETTE_PARTIELLE", result.getStatut());

        // Vérifier que stock mis à jour
        verify(productRepository, times(1)).save(argThat(p -> p.getStock() == 48));

        // Vérifier save vente
        verify(saleRepository, times(1)).save(any(Sale.class));
    }
}
