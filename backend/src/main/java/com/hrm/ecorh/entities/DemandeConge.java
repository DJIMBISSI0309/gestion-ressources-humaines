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
@Table(name = "demandes_conge", indexes = {
        @Index(name = "idx_dc_employe",  columnList = "employe_id"),
        @Index(name = "idx_dc_etat",     columnList = "etat_conge"),
        @Index(name = "idx_dc_type",     columnList = "type_conge"),
        @Index(name = "idx_dc_dates",    columnList = "date_debut, date_fin")
})
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeConge {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /* ── Employé concerné ─────────────────────────────────────────── */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    /* ── Responsable RH qui traite la demande ─────────────────────── */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_rh_id")
    private ResponsableRH responsableRH;

    /* ── Période ──────────────────────────────────────────────────── */
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Column(name = "nombre_jrs", nullable = false)
    private Integer nombreJours;

    /* ── Type et état ─────────────────────────────────────────────── */
    @Enumerated(EnumType.STRING)
    @Column(name = "type_conge", nullable = false, length = 30)
    private TypeConge typeConge;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "etat_conge", nullable = false, length = 30)
    private EtatConge etatConge = EtatConge.EN_ATTENTE;

    /* ── Motif et commentaire ─────────────────────────────────────── */
    @Column(length = 500)
    private String motif;

    @Column(name = "commentaire_rh", length = 500)
    private String commentaireRH;    // renseigné lors de la validation/refus

    /* ── Traçabilité traitement ───────────────────────────────────── */
    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;

    /* ── Audit JPA ────────────────────────────────────────────────── */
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
