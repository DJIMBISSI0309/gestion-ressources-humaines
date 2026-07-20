package com.hrm.ecorh.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * Rendez-vous d'entretien planifié pour un {@link Candidat}.
 * Contient optionnellement une {@link FicheEntretien} remplie après l'entretien.
 */
@Entity
@Table(name = "rendezvous", indexes = {
        @Index(name = "idx_rdv_candidat",  columnList = "candidat_id"),
        @Index(name = "idx_rdv_date",      columnList = "date_entretien"),
        @Index(name = "idx_rdv_statut",    columnList = "statut")
})
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidat_id", nullable = false)
    private Candidat candidat;

    @Column(name = "date_entretien", nullable = false)
    private LocalDate date;

    @Column(name = "heure_entretien", nullable = false)
    private LocalTime heure;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_entretien", nullable = false, length = 30)
    private TypeEntretien typeEntretien;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 30)
    private StatutRendezVous statut = StatutRendezVous.PLANIFIE;

    @Column(length = 500)
    private String notes;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    /** Lieu ou lien visioconférence */
    @Column(length = 300)
    private String lieu;

    /** Durée prévue en minutes */
    @Column(name = "duree_minutes")
    private Integer dureeMinutes;

    /** Fiche d'évaluation remplie après l'entretien (null si pas encore réalisé) */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "fiche_entretien_id")
    private FicheEntretien ficheEntretien;

    // ── Audit ──────────────────────────────────────────────────────────────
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
