package com.hrm.ecorh.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Fournit l'identité de l'utilisateur courant pour les champs
 * @CreatedBy / @LastModifiedBy de JPA Auditing.
 */
@EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl")
@Configuration
public class AuditConfig {

    @Bean
    public AuditorAware<String> auditorAwareImpl() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()
                    || "anonymousUser".equals(auth.getPrincipal())) {
                return Optional.of("SYSTEM");
            }
            return Optional.of(auth.getName());
        };
    }
}
