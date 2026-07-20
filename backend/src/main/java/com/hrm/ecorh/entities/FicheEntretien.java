package com.hrm.ecorh.entities;

import lombok.*;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Fiche d'évaluation remplie par le recruteur à l'issue d'un entretien.
 * Relation 1-1 avec {@link RendezVous}.
 */
@Entity
@Table(name = "fiches_entretien")
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FicheEntretien {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 150)
    private String recruteur;

    // ── Évaluations (notes 1-5) ───────────────────────────────────────────
    @Column(name = "technique_evaluation")
    private Integer techniqueEvaluation;        // note /5

    @Column(name = "communication_evaluation")
    private Integer communicationEvaluation;    // note /5

    @Column(name = "motivation_evaluation")
    private Integer motivationEvaluation;       // note /5

    @Column(name = "preparation_evaluation")
    private Integer preparationEvaluation;      // note /5

    @Column(name = "commentaire_recruteur", length = 1000)
    private String commentaireRecruteur;

    /** Note globale calculée (moyenne des 4 critères) — peut être saisie manuellement */
    private Double note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DecisionEntretien decision;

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

    /**
     * Calcule automatiquement la note globale (moyenne des critères renseignés).
     */
    @PrePersist
    @PreUpdate
    public void calculerNoteGlobale() {
        long count = 0; double sum = 0;
        if (techniqueEvaluation     != null) { sum += techniqueEvaluation;     count++; }
        if (communicationEvaluation != null) { sum += communicationEvaluation; count++; }
        if (motivationEvaluation    != null) { sum += motivationEvaluation;    count++; }
        if (preparationEvaluation   != null) { sum += preparationEvaluation;   count++; }
        if (count > 0 && this.note == null) {
            this.note = Math.round((sum / count) * 10.0) / 10.0;
        }
    }
}
