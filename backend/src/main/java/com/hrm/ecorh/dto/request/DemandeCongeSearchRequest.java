package com.hrm.ecorh.dto.request;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import com.hrm.ecorh.entities.EtatConge;
import com.hrm.ecorh.entities.TypeConge;

import java.time.LocalDate;

/**
 * Paramètres de recherche dynamique des demandes de congé.
 */
@Data
public class DemandeCongeSearchRequest {

    private String    employeId;
    private String    employeMatricule;
    private TypeConge typeConge;
    private EtatConge etatConge;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebutFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebutTo;

    private String annee;   // ex : "2026" — filtre sur l'année de la demande

    // Pagination
    private int    page    = 0;
    private int    size    = 10;
    private String sortBy  = "createdAt";
    private String sortDir = "desc";
}
