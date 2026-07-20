package com.hrm.ecorh.entities;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/** 
 * Journal d'audit personnalisé.
 * Enregistre toutes les actions métier (création, activation, désactivation, etc.)
 * avec l'auteur, la cible et les détails.
 */
@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_performed_by", columnList = "performed_by"),
        @Index(name = "idx_audit_entity_id",    columnList = "entity_id"),
        @Index(name = "idx_audit_action",        columnList = "action"),
        @Index(name = "idx_audit_timestamp",     columnList = "timestamp")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /** Qui a effectué l'action */
    @Column(name = "performed_by", nullable = false, length = 150)
    private String performedBy;

    /** Type d'action */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AuditAction action;

    /** Nom de l'entité cible (ex : "Employe", "ResponsableRH") */
    @Column(name = "entity_type", length = 50)
    private String entityType;

    /** ID de l'entité cible */
    @Column(name = "entity_id", length = 100)
    private String entityId;

    /** Description lisible de l'action */
    @Column(length = 500)
    private String details;

    /** Adresse IP de la requête */
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @CreatedDate
    @Column(name = "timestamp", updatable = false)
    private LocalDateTime timestamp;

}
