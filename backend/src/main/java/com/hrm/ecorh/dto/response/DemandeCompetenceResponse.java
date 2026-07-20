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
public class DemandeCompetenceResponse {
    private String        id;
    private String        employeId;
    private String        employeNomComplet;
    private String        nom;
    private String        niveau;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate     dateAcquisition;
    private String        justification;
    private StatutDemande statut;
    private String        commentaireRH;
    private String        traitePar;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateTraitement;
    private String        competenceCarriereId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private String        createdBy;
}
