package com.hrm.ecorh.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Chemin de progression souhaité dans le cadre d'un {@link PlanCarriere}.
 */
@Entity
@Table(name = "chemins_progression")
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheminProgression {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "poste_souhaite", nullable = false, length = 150)
    private String posteSouhaite;

    @Column(name = "delai_estime")
    private Integer delaiEstime;      // en mois

    @ElementCollection
    @CollectionTable(
        name = "competences_requises",
        joinColumns = @JoinColumn(name = "chemin_id")
    )
    @Column(name = "competence", length = 150)
    @Builder.Default
    private List<String> competencesRequises = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
