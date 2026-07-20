package com.hrm.ecorh.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Compétence détenue par un employé.
 * Relation N-1 avec {@link Carriere}.
 */
@Entity
@Table(name = "competences")
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Competence {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 50)
    private String niveau;           // ex : Débutant, Intermédiaire, Expert

    @Column(name = "date_acquisition")
    private LocalDate dateAcquisition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carriere_id", nullable = false)
    private Carriere carriere;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
