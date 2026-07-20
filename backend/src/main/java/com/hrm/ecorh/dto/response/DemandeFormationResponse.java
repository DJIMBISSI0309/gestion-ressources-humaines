package com.hrm.ecorh.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutDemande;

import lombok.*;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class DemandeFormationResponse {
    private String        id;
    private String        employeId;
    private String        employeNomComplet;
    private String        type;
    private String        description;
    private String        priorite;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate     echeance;
    private String        justification;
    private StatutDemande statut;
    private String        commentaireRH;
    private String        traitePar;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateTraitement;
    /** ID du BesoinFormation créé si approuvée */
    private String        besoinFormationCarriereId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private String        createdBy;
}
