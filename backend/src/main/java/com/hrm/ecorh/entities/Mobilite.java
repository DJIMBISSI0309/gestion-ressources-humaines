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
 * Mobilité interne d'un employé (changement de poste / département).
 * Relation N-1 avec {@link Carriere}.
 */
@Entity
@Table(name = "mobilites")
@Audited
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mobilite {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 80)
    private String type;              // ex : Promotion, Mutation, Reconversion

    @Column(name = "ancien_poste", length = 150)
    private String ancienPoste;

    @Column(name = "nouveau_poste", nullable = false, length = 150)
    private String nouveauPoste;

    @Column(name = "date_mobilite")
    private LocalDate date;

    @Column(length = 500)
    private String raison;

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
