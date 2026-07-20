package com.hrm.ecorh.dto.response;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutCandidature;
/**
 * Vue complète d'un candidat avec tous ses rendez-vous.
 */
@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class CandidatResponse {
    private String id;
    private String matricule;
    private String nom;
    private String prenom;
    private String email;
    private String cin;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateNaissance;
    private String adresse;
    private String telephone;
    private String post;
    private String niveauEtude;
    private String experience;
    private String anneeObtention;
    // URLs de téléchargement des documents
    private String cvUrl;
    private String lettreMotivationUrl;
    private String diplomeUrl;
    private StatutCandidature statut;
    private List<RendezVousResponse> rendezvous;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}

