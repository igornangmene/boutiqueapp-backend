package com.boutiqueapp.backend.service;

import com.boutiqueapp.backend.dto.*;
import com.boutiqueapp.backend.entity.Boutique;
import com.boutiqueapp.backend.entity.User;
import com.boutiqueapp.backend.repository.BoutiqueRepository;
import com.boutiqueapp.backend.repository.UserRepository;
import com.boutiqueapp.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BoutiqueRepository boutiqueRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        // Créer l'utilisateur
        User user = new User();
        user.setNom(request.getNom());
        user.setEmail(request.getEmail());
        user.setTelephone(request.getTelephone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.GERANT);
        user.setCreatedAt(LocalDateTime.now());

        user = userRepository.save(user);

        // Créer la boutique (1 mois gratuit)
        Boutique boutique = new Boutique();
        boutique.setNom(request.getNomBoutique());
        boutique.setAdresse(request.getAdresseBoutique());
        boutique.setTelephone(request.getTelephone());
        boutique.setUser(user);
        boutique.setAbonnementActif(true);
        boutique.setDateExpiration(LocalDateTime.now().plusMonths(1));
        boutique.setCreatedAt(LocalDateTime.now());

        boutique = boutiqueRepository.save(boutique);

        // Générer le token JWT
        String token = jwtUtil.generateToken(user.getEmail());

        // Créer les DTOs
        UserDTO userDTO = new UserDTO(
                user.getId(),
                user.getNom(),
                user.getEmail(),
                user.getTelephone(),
                user.getRole().name()
        );

        BoutiqueDTO boutiqueDTO = new BoutiqueDTO(
                boutique.getId(),
                boutique.getNom(),
                boutique.getAdresse(),
                boutique.getTelephone(),
                boutique.getAbonnementActif(),
                boutique.getDateExpiration()
        );

        return new AuthResponse(token, userDTO, boutiqueDTO);
    }

    public AuthResponse login(LoginRequest request) {
        // Authentifier l'utilisateur
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Récupérer l'utilisateur
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Récupérer la boutique
        Boutique boutique = boutiqueRepository.findByUserId(user.getId())
                .orElse(null);

        // Générer le token JWT
        String token = jwtUtil.generateToken(user.getEmail());

        // Créer les DTOs
        UserDTO userDTO = new UserDTO(
                user.getId(),
                user.getNom(),
                user.getEmail(),
                user.getTelephone(),
                user.getRole().name()
        );

        BoutiqueDTO boutiqueDTO = null;
        if (boutique != null) {
            boutiqueDTO = new BoutiqueDTO(
                    boutique.getId(),
                    boutique.getNom(),
                    boutique.getAdresse(),
                    boutique.getTelephone(),
                    boutique.getAbonnementActif(),
                    boutique.getDateExpiration()
            );
        }

        return new AuthResponse(token, userDTO, boutiqueDTO);
    }
}