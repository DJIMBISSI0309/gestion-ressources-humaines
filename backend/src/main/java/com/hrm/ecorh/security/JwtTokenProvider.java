package com.hrm.ecorh.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Composant responsable de la génération, validation et extraction
 * des informations contenues dans les tokens JWT.
 */
@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration:600000}")
    private long jwtExpiration;

    // ── Génération ──────────────────────────────────────────────────────────

    /**
     * Génère un token JWT signé à partir d'une Authentication Spring Security.
     */
    public String generateToken(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return buildToken(userDetails.getUsername());
    }

    public String generateToken(UserDetails userDetails) {
       return buildToken(userDetails.getUsername());
     }

    /**
     * Génère un token JWT à partir d'un email directement.
     */
    public String generateToken(String email) {
        return buildToken(email);
    }

    private String buildToken(String subject) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    // ── Extraction ───────────────────────────────────────────────────────────

    public String getEmailFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    public Date getExpirationFromToken(String token) {
        return parseClaims(token).getExpiration();
    }

    // ── Validation ───────────────────────────────────────────────────────────

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (MalformedJwtException ex) {
            log.error("JWT malformé : {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.error("JWT expiré : {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.error("JWT non supporté : {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.error("JWT vide ou null : {}", ex.getMessage());
        }
        return false;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public long getExpirationMs() {
        return jwtExpiration;
    }

  
}
