package com.hrm.ecorh.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;

import java.time.LocalDate;




/**
 * Entité Employé — hérite de User et ajoute des informations personnelles et professionnelles.
 * Géré par le Responsable RH.
 */
@Entity
@Table(name = "employes")
@PrimaryKeyJoinColumn(name = "user_id")
@DiscriminatorValue("EMPLOYE")
@Audited
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Employe extends User {

    @Column(unique = true, nullable = false, length = 20)
    private String matricule;

    @Column(unique = true, length = 20)
    private String cin;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    @Column(length = 255)
    private String adresse;

    @Column(length = 20)
    private String telephone;

    @Column(length = 100)
    private String post;

    @Column(name = "photo_url", length = 500)
    private String photo;
}

