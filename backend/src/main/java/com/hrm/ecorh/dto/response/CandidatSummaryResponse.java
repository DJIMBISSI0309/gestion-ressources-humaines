package com.hrm.ecorh.dto.response;

import lombok.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutCandidature;

/**
 * Vue allégée d'un candidat utilisée dans les listes paginées.
 */
@Data
@Builder 
@NoArgsConstructor
@AllArgsConstructor
public class CandidatSummaryResponse {
    private String id;
    private String matricule;
    private String nom;
    private String prenom;
    private String email;
    private String post;
    private String niveauEtude;
    private StatutCandidature statut;
    private boolean hasCv;
    private boolean hasLettreMotivation;
    private boolean hasDiplome;
    private int     nbEntretiens;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}

