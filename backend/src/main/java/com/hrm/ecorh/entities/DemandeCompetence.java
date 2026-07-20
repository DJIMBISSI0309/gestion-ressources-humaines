package com.hrm.ecorh.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
@Entity
@Table(name = "demandes_competence", indexes = {
        @Index(name = "idx_dc_employe_id", columnList = "employe_id"),
        @Index(name = "idx_dc_statut",     columnList = "statut")
})
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeCompetence {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /** Identifiant de l'employé demandeur */
    @Column(name = "employe_id", nullable = false)
    private String employeId;

    // ── Compétence souhaitée ──────────────────────────────────────────────
    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 50)
    private String niveau;           // Débutant | Intermédiaire | Expert

    @Column(name = "date_acquisition")
    private LocalDate dateAcquisition;

    @Column(length = 500)
    private String justification;    // pourquoi l'employé la déclare

    // ── Traitement RH ─────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private StatutDemande statut = StatutDemande.EN_ATTENTE;

    @Column(name = "commentaire_rh", length = 500)
    private String commentaireRH;

    @Column(name = "traite_par", length = 150)
    private String traitePar;

    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;

    /** ID de la Compétence créée dans la Carrière après approbation */
    @Column(name = "competence_carriere_id")
    private String competenceCarriereId;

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
