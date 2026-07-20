package com.hrm.ecorh.dto.request;

import com.hrm.ecorh.entities.StatutCandidature;

import lombok.Data;

/**
 * Paramètres de recherche dynamique des candidatures.
 */
@Data
public class CandidatSearchRequest {

    private String nom;
    private String prenom;
    private String post;
    private String niveauEtude;
    private String matricule;
    private StatutCandidature statut;

    // Pagination
    private int  page    = 0;
    private int  size    = 10;
    private String sortBy  = "createdAt";
    private String sortDir = "desc";
}

