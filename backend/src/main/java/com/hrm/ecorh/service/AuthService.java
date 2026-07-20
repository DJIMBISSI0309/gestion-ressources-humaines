package com.hrm.ecorh.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrm.ecorh.dto.request.LoginRequest;
import com.hrm.ecorh.dto.response.AuthResponse;
import com.hrm.ecorh.entities.AuditAction;
import com.hrm.ecorh.entities.User;
import com.hrm.ecorh.repository.UserRepository;
import com.hrm.ecorh.security.JwtTokenProvider;

/**
 * Service d'authentification.
 * Délègue la vérification des credentials à Spring Security
 * puis génère un token JWT en cas de succès.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider      tokenProvider;
    private final UserRepository        userRepository;
    private final AuditLogService       auditLogService;

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress) {
        // Spring Security vérifie les credentials et lève une exception si incorrect
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Mise à jour du flag connecte
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();
        user.setConnecte(true);
        userRepository.save(user);

        String token = tokenProvider.generateToken(authentication);

        auditLogService.log(
            user.getEmail(), AuditAction.LOGIN,
            "User", user.getId(),
            "Connexion réussie", ipAddress
        );

        log.info("Connexion réussie pour : {}", user.getEmail());

        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationMs())
                .userId(user.getId())
                .email(user.getEmail())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .role(user.getRole().name())
                .build();
    }

    @Transactional
    public void logout(String email, String ipAddress) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setConnecte(false);
            userRepository.save(user);
            auditLogService.log(
                email, AuditAction.LOGOUT,
                "User", user.getId(),
                "Déconnexion", ipAddress
            );
            log.info("Déconnexion de : {}", email);
        });
    }
}
