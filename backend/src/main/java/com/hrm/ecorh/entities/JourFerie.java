package com.hrm.ecorh.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "jours_feries", indexes = {
        @Index(name = "idx_jf_date",  columnList = "date_ferie"),
        @Index(name = "idx_jf_annee", columnList = "annee")
})
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JourFerie {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 200)
    private String libelle;                      // ex : "Fête du Travail"

    @Column(name = "date_ferie", nullable = false)
    private LocalDate date;

    @Column(length = 20)
    private String jour;                         // ex : "Jeudi"

    @Column(name = "nombre_de_jours", nullable = false)
    @Builder.Default
    private Integer nombreDeJours = 1;

    @Column(nullable = false, length = 4)
    private String annee;                        // ex : "2026"

    @Column(name = "est_recurrent")
    @Builder.Default
    private Boolean estRecurrent = false;        // vrai si férié chaque année

    // ── Audit ──────────────────────────────────────────────────────────
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false, length = 150)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", length = 150)
    private String updatedBy;
}
