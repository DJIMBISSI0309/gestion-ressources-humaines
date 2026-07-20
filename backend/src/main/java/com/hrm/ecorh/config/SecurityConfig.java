package com.hrm.ecorh.config;


import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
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
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // .anonymous(AbstractHttpConfigurer::disable)
            .exceptionHandling(ex ->
                ex.authenticationEntryPoint(authEntryPoint))
            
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

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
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

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
