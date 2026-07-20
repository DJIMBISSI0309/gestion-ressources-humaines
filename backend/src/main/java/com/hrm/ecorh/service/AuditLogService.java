package com.hrm.ecorh.service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.hrm.ecorh.entities.AuditAction;
import com.hrm.ecorh.entities.AuditLog;
import com.hrm.ecorh.repository.AuditLogRepository;

/**
 * Service de journalisation des actions métier.
 * Les enregistrements sont persistés de façon asynchrone.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /** Surcharge acceptant un HttpServletRequest — extrait l'IP automatiquement. */
    @Async
    public void log(String performedBy, AuditAction action,
                    String entityType, String entityId,
                    String details, HttpServletRequest request) {
        persist(performedBy, action, entityType, entityId, details, extractIp(request));
    }

    /** Surcharge acceptant une IP déjà extraite (ex : AuthService). */
    @Async
    public void log(String performedBy, AuditAction action,
                    String entityType, String entityId,
                    String details, String ipAddress) {
        persist(performedBy, action, entityType, entityId, details,
                ipAddress != null ? ipAddress : "UNKNOWN");
    }

    // ── Noyau ─────────────────────────────────────────────────────────────────

    private void persist(String performedBy, AuditAction action,
                         String entityType, String entityId,
                         String details, String ip) {
        AuditLog entry = AuditLog.builder()
                .performedBy(performedBy)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .ipAddress(ip)
                .build();

        auditLogRepository.save(entry);
        log.info("[AUDIT] {} | {} | {} ({}) | ip={} | {}",
                 performedBy, action, entityType, entityId, ip, details);
    }

    // ── Helper IP ─────────────────────────────────────────────────────────────

    private String extractIp(HttpServletRequest request) {
        if (request == null) return "UNKNOWN";
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
