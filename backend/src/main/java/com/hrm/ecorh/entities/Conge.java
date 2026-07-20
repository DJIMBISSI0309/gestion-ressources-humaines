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
@Table(name = "conges", indexes = {
        @Index(name = "idx_cg_employe", columnList = "employe_id"),
        @Index(name = "idx_cg_dates",   columnList = "date_debut, date_fin"),
        @Index(name = "idx_cg_type",    columnList = "type_conge"),
        @Index(name = "idx_cg_etat",    columnList = "etat_conge")
})
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Conge {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /* ── Employé ───────────────────────────────────────────────────── */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    /* ── Demande source (peut être null si congé créé directement) ── */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_conge_id", unique = true)
    private DemandeConge demandeConge;

    /* ── Période ───────────────────────────────────────────────────── */
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Column(name = "nombre_jrs", nullable = false)
    private Integer nombreJours;

    /* ── Caractéristiques ─────────────────────────────────────────── */
    @Enumerated(EnumType.STRING)
    @Column(name = "type_conge", nullable = false, length = 30)
    private TypeConge typeConge;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "etat_conge", nullable = false, length = 30)
    private EtatConge etatConge = EtatConge.APPROUVE;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(length = 500)
    private String motif;

    /* ── Audit JPA ─────────────────────────────────────────────────── */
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
