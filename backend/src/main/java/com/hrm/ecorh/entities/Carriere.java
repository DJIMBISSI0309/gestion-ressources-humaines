package com.hrm.ecorh.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Agrégat racine du module Carrière.
 *
 * <p>Chaque {@link Employe} possède exactement une {@link Carriere}.
 * Elle regroupe son poste actuel, ses compétences, ses besoins de formation,
 * ses mobilités internes et son plan de carrière.
 */
@Entity
@Table(name = "carrieres")
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Carriere {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /* ── Employe propriétaire (1-1) ───────────────────────────── */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id", unique = true, nullable = false)
    private Employe employe;

    /* ── Poste actuel (1-1) ───────────────────────────────────── */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "poste_actuel_id")
    private PosteActuel posteActuel;

    /* ── Compétences (1-N) ────────────────────────────────────── */
    @OneToMany(mappedBy = "carriere",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    @Builder.Default
    private List<Competence> competences = new ArrayList<>();

    /* ── Besoins de formation (1-N) ───────────────────────────── */
    @OneToMany(mappedBy = "carriere",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    @Builder.Default
    private List<BesoinFormation> besoinsFormation = new ArrayList<>();

    /* ── Mobilités internes (1-N) ─────────────────────────────── */
    @OneToMany(mappedBy = "carriere",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    @Builder.Default
    private List<Mobilite> mobilites = new ArrayList<>();

    /* ── Plan de carrière (1-1) ───────────────────────────────── */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_carriere_id")
    private PlanCarriere planCarriere;

    /* ── Audit JPA ────────────────────────────────────────────── */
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

    /* ── Helpers d'ajout (maintien de la cohérence bidirectionnelle) ── */

    public void addCompetence(Competence c) {
        c.setCarriere(this);
        this.competences.add(c);
    }

    public void addBesoinFormation(BesoinFormation b) {
        b.setCarriere(this);
        this.besoinsFormation.add(b);
    }

    public void addMobilite(Mobilite m) {
        m.setCarriere(this);
        this.mobilites.add(m);
    }
}
