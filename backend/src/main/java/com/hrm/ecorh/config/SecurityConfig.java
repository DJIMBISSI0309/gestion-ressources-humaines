package com.hrm.ecorh.config;


import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.hrm.ecorh.security.JwtAuthenticationEntryPoint;
import com.hrm.ecorh.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter      jwtAuthFilter;
    private final JwtAuthenticationEntryPoint  authEntryPoint;
    private final UserDetailsService           userDetailsService;
    

     // Origines frontend autorisées (injecter depuis application.yml)
    @Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:3000}")
    private List<String> allowedOrigins;

    //Routes publiques
    private static final String[] PUBLIC_URLS = {
        "/auth/**",
        "/swagger-ui/**",
        "/swagger-ui.html",
        "/api-docs/**",
        "/v3/api-docs/**",
        "/actuator/health"
    };

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)

            // ── CORS : DOIT autoriser credentials car le navigateur
            //    envoie le cookie httpOnly automatiquement
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // .anonymous(AbstractHttpConfigurer::disable)
            .exceptionHandling(ex ->
                ex.authenticationEntryPoint(authEntryPoint)
                .accessDeniedHandler(accessDeniedHandler())
                )
            
            //      .accessDeniedHandler((request, response, deniedException) -> {
            //         response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN);
            //         response.setContentType(org.springframework.http.MediaType.APPLICATION_JSON_VALUE);
            //         response.getWriter().write(
            //             "{\"success\":false,\"message\":\"Accès refusé — permissions insuffisantes\"}"
            //         );
            //     })
            // )
            .authorizeHttpRequests(auth -> auth
                // Routes publiques
                .requestMatchers(PUBLIC_URLS).permitAll()
                // Administration — Responsables RH
                .requestMatchers("/admin/**")
                    .hasRole("ADMINISTRATEUR")
                // Responsable RH — Employés
                .requestMatchers(HttpMethod.POST, "/rh/**")
                    .hasRole("RESPONSABLE_RH")
                .requestMatchers(HttpMethod.PUT, "/rh/**")
                    .hasRole("RESPONSABLE_RH")
                .requestMatchers(HttpMethod.PATCH, "/rh/**")
                    .hasRole("RESPONSABLE_RH")
                .requestMatchers(HttpMethod.DELETE, "/rh/**")
                    .hasRole("RESPONSABLE_RH")
                .requestMatchers(HttpMethod.GET, "/rh/**")
                    .hasAnyRole("RESPONSABLE_RH", "ADMINISTRATEUR")
                // Audit logs
                .requestMatchers("/audit/**")
                    .hasRole("ADMINISTRATEUR")
                // Toute autre requête authentifiée
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


     // ── CORS ──────────────────────────────────────────────────────────
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        //  IMPORTANT : avec allowCredentials=true, on DOIT lister
        //   les origines explicitement — le wildcard "*" est interdit.
        config.setAllowedOrigins(allowedOrigins);

        config.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        //  CRITIQUE : permet au navigateur d'envoyer les cookies
        //   (dont jwt_token httpOnly) avec chaque requête cross-origin.
        config.setAllowCredentials(true);

        // Le navigateur peut mettre en cache la réponse CORS preflight 1h
        config.setMaxAge(3600L);

        // Expose Set-Cookie pour que le navigateur accepte le cookie de login
        config.setExposedHeaders(List.of("Set-Cookie"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    // ── AccessDeniedHandler : 401 si anonyme, 403 si rôle insuffisant ─
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, ex) -> {
            var auth = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication();

            boolean anonymous = auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken;

            if (anonymous) {
                authEntryPoint.commence(request, response,
                    new org.springframework.security.authentication
                            .InsufficientAuthenticationException(
                                "Authentification requise", ex));
            } else {
                response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN);
                response.setContentType(
                    org.springframework.http.MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(
                    "{\"success\":false," +
                    "\"message\":\"Accès refusé — permissions insuffisantes\"}");
            }
        };
    }

    // ── Beans Spring Security ─────────────────────────────────────────
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }




    // @Bean
    // public DaoAuthenticationProvider authenticationProvider() {
    //     DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
    //     provider.setUserDetailsService(userDetailsService);
    //     provider.setPasswordEncoder(passwordEncoder());
    //     return provider;
    // }

    // @Bean
    // public AuthenticationManager authenticationManager(
    //         AuthenticationConfiguration config) throws Exception {
    //     return config.getAuthenticationManager();
    // }

    // @Bean
    // public PasswordEncoder passwordEncoder() {
    //     return new BCryptPasswordEncoder(12);
    // }

    // @Bean
    // public CorsConfigurationSource corsConfigurationSource() {
    //     CorsConfiguration config = new CorsConfiguration();
    //     config.setAllowedOriginPatterns(List.of("*"));
    //     config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    //     config.setAllowedHeaders(List.of("*"));
    //     config.setAllowCredentials(true);
    //     config.setMaxAge(3600L);

    //     UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    //     source.registerCorsConfiguration("/**", config);
    //     return source;
    // }
}
