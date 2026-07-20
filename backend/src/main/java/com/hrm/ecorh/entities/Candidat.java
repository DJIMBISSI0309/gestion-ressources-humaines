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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Candidat à un poste — agrégat racine du module Recrutement.
 *
 * <p>Contient les informations personnelles, les documents (CV, lettre,
 * diplôme stockés comme chemins de fichiers), et la liste des
 * rendez-vous d'entretien planifiés.
 */
@Entity
@Table(name = "candidats", indexes = {
        @Index(name = "idx_candidat_email",     columnList = "email"),
        @Index(name = "idx_candidat_matricule",  columnList = "matricule"),
        @Index(name = "idx_candidat_statut",     columnList = "statut")
})
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // ── Identification ────────────────────────────────────────────────────
    @Column(unique = true, nullable = false, length = 20)
    private String matricule;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(unique = true, nullable = false, length = 150)
    private String email;

    @Column(unique = true, length = 20)
    private String cin;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    @Column(length = 255)
    private String adresse;

    @Column(length = 20)
    private String telephone;

    // ── Poste visé ────────────────────────────────────────────────────────
    @Column(nullable = false, length = 150)
    private String post;                   // Poste sollicité

    @Column(name = "niveau_etude", length = 100)
    private String niveauEtude;

    @Column(length = 500)
    private String experience;

    // ── Documents (chemins de fichiers) ───────────────────────────────────
    @Column(name = "cv_url", length = 500)
    private String cv;                     // chemin fichier CV (PDF)

    @Column(name = "lettre_motivation_url", length = 500)
    private String lettreMotivation;

    @Column(name = "diplome_url", length = 500)
    private String diplome;

    @Column(name = "annee_obtention", length = 10)
    private String anneeObtention;

    // ── Statut candidature ─────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 30)
    private StatutCandidature statut = StatutCandidature.SOUMISE;

    // ── Entretiens (1-N) ───────────────────────────────────────────────────
    @OneToMany(mappedBy = "candidat",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    @Builder.Default
    private List<RendezVous> rendezvous = new ArrayList<>();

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

    // ── Helper bidirectionnel ──────────────────────────────────────────────
    public void addRendezVous(RendezVous rdv) {
        rdv.setCandidat(this);
        this.rendezvous.add(rdv);
    }
}
