package com.hrm.ecorh.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
// import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

import static com.hrm.ecorh.controller.AuthController.JWT_COOKIE;

/**
 * Filtre HTTP exécuté une fois par requête.
 * Filtre Spring Security qui lit le JWT depuis le cookie httpOnly
 * {@value com.hrm.ecorh.controller.AuthController#JWT_COOKIE}.
 * Extrait le token JWT de l'en-tête Authorization, le valide,
 * puis injecte l'Authentication dans le SecurityContext.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // try {
        //     String jwt = extractTokenFromRequest(request);

        //     if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
        //         String email = tokenProvider.getEmailFromToken(jwt);

        //         UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        //         UsernamePasswordAuthenticationToken auth =
        //                 new UsernamePasswordAuthenticationToken(
        //                         userDetails, null, userDetails.getAuthorities());
        //         auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        //         SecurityContextHolder.getContext().setAuthentication(auth);
        //         log.debug("Authentification réussie pour l'utilisateur : {}", email);
        //     }
        // } catch (Exception ex) {
        //     log.error("Impossible d'initialiser l'authentification : {}", ex.getMessage());
        // }

        try {
            // ── 1. Lire le token depuis le cookie httpOnly ──────────────
            //    On N'utilise PLUS le header Authorization.
            //    Le cookie est posé par le serveur au login et n'est
            //    jamais accessible depuis JavaScript (httpOnly).
            String token = readCookie(request, JWT_COOKIE);

            // ── 2. Valider le token ────────────────────────────────────
            if (token != null && jwtTokenProvider.validateToken(token)) {

                String email = jwtTokenProvider.getEmailFromToken(token);

                // ── 3. Charger UserDetails ─────────────────────────────
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // ── 4. Injecter dans le SecurityContext ────────────────
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            // Token invalide ou expiré : on ne bloque pas ici.
            // L'absence d'authentification dans le SecurityContext suffira
            // à déclencher une 401 via JwtAuthenticationEntryPoint.
            log.debug("Impossible de valider le token JWT : {}", ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extrait le token de l'en-tête "Authorization: Bearer <token>".
     */
    // private String extractTokenFromRequest(HttpServletRequest request) {
    //     String bearerToken = request.getHeader("Authorization");
    //     if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
    //         return bearerToken.substring(7);
    //     }
    //     return null;
    // }

    // ── Helper : lire la valeur d'un cookie par son nom ──────────────
    private String readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;

        return Arrays.stream(cookies)
                .filter(c -> name.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }
}
