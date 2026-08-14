package com.hrm.ecorh.controller;

import com.hrm.ecorh.dto.request.LoginRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.AuthResponse;
import com.hrm.ecorh.security.JwtTokenProvider;
import com.hrm.ecorh.security.impl.UserDetailsServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.hrm.ecorh.entities.User;
import com.hrm.ecorh.repository.UserRepository;
import com.hrm.ecorh.exception.ResourceNotFoundException;

import java.time.Duration;
/**
 * Contrôleur d'authentification JWT via cookie httpOnly.
 *
 * <p><b>Pourquoi cookie httpOnly et pas localStorage ?</b>
 * <ul>
 *   <li>Un cookie httpOnly est <em>inaccessible depuis JavaScript</em> :
 *       aucune attaque XSS ne peut le lire.</li>
 *   <li>Le cookie est envoyé automatiquement par le navigateur
 *       sur chaque requête (même domaine / même origine) sans que
 *       le frontend ait besoin de gérer le token manuellement.</li>
 *   <li>SameSite=Strict bloque les attaques CSRF cross-origin.</li>
 * </ul>
 *
 * <p>Le corps de la réponse de login retourne quand même les infos
 * utilisateur (id, nom, rôle) pour que le frontend sache <em>qui</em>
 * est connecté, mais <b>sans le token</b>.
 */
@Tag(name = "Authentification", description = "Login et logout JWT")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    // private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider      jwtTokenProvider;
    private final UserRepository        userRepository;

  @Value("${jwt.expiration:600000}")
    private long jwtExpiration;         // en millisecondes

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;       // true en HTTPS / production

    // ----- Nom du cookie JWT ---------------------------------------------
    public static final String JWT_COOKIE = "jwt_token";

    // ===============================================
    //  POST /auth/login
    // ===============================================

    @Operation(summary = "Connexion — pose un cookie httpOnly jwt_token")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse httpResponse) {

        // 1. Authentifier (lève AuthenticationException si echec)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // 2. Générer le token JWT
        String token = jwtTokenProvider.generateToken(userDetails);

        // 3. Poser le cookie httpOnly (inaccessible depuis JS)
        ResponseCookie cookie = ResponseCookie.from(JWT_COOKIE, token)
                .httpOnly(true)                            // ← JS ne peut pas lire ce cookie
                .secure(cookieSecure)                      // true = HTTPS uniquement (prod)
                .path("/")                                 // disponible sur toutes les routes
                .maxAge(Duration.ofMillis(jwtExpiration))  // même durée que le token
                .sameSite("Strict")                        // bloque les requêtes CSRF cross-site
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        // 4. Récupérer les infos utilisateur (sans le token)
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email",
                        userDetails.getUsername()));

        // 5. Réponse : infos utilisateur SANS le token
        //    Le token est dans le cookie — pas besoin de l'exposer au JS
        AuthResponse body = AuthResponse.builder()
                .userId     (user.getId())
                .email      (user.getEmail())
                .nom        (user.getNom())
                .prenom     (user.getPrenom())
                .role       (user.getRole().name())
                // expiresIn en secondes : le frontend stocke Date.now() + expiresIn*1000
                // pour savoir quand la session expire — sans jamais voir le token lui-même
                .expiresIn  (jwtExpiration / 1000)
                // accessToken = null intentionnel : le token est dans le cookie httpOnly
                .accessToken(null)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Connexion réussie",body));
    }

    // ===================================================
    //  POST /auth/logout
    // ===================================================

    @Operation(summary = "Déconnexion — supprime le cookie jwt_token")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletResponse httpResponse) {

        // Effacer le cookie en le posant avec maxAge = 0
        ResponseCookie clearCookie = ResponseCookie.from(JWT_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)           // expiration immédiate → le navigateur le supprime
                .sameSite("Strict")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, clearCookie.toString());

        return ResponseEntity.ok(ApiResponse.success("Déconnecté avec succès"));
    }

    //===========================================================
    //  GET /auth/me — valider la session depuis le frontend
    // ===========================================================

    @Operation(summary = "Valider la session courante (cookie) et retourner l'utilisateur")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthResponse>> me(
            
            UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email",
                        userDetails.getUsername()));

        AuthResponse body = AuthResponse.builder()
                .userId (user.getId())
                .email  (user.getEmail())
                .nom    (user.getNom())
                .prenom (user.getPrenom())
                .role   (user.getRole().name())
                .build();

        return ResponseEntity.ok(ApiResponse.success(body));
    }




    // @Operation(
    //     summary = "Connexion",
    //     description = "Authentifie un utilisateur et retourne un token JWT Bearer."
    // )
    // @PostMapping("/login")
    // public ResponseEntity<ApiResponse<AuthResponse>> login(
    //         @Valid @RequestBody LoginRequest request,
    //         HttpServletRequest httpRequest) {

    //     AuthResponse response = authService.login(request, getClientIp(httpRequest));
    //     return ResponseEntity.ok(
    //             ApiResponse.success("Connexion réussie", response));
    // }

    // @Operation(summary = "Déconnexion", description = "Marque l'utilisateur comme déconnecté.")
    // @PostMapping("/logout")
    // public ResponseEntity<ApiResponse<Void>> logout(
    //         @AuthenticationPrincipal UserDetails userDetails,
    //         HttpServletRequest httpRequest) {

    //     authService.logout(userDetails.getUsername(), getClientIp(httpRequest));
    //     return ResponseEntity.ok(ApiResponse.success("Déconnexion réussie"));
    // }

    // private String getClientIp(HttpServletRequest request) {
    //     String forwarded = request.getHeader("X-Forwarded-For");
    //     return (forwarded != null && !forwarded.isBlank())
    //             ? forwarded.split(",")[0].trim()
    //             : request.getRemoteAddr();
    // }
}
