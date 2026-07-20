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
public class DemandeMobiliteResponse {
    private String        id;
    private String        employeId;
    private String        employeNomComplet;
    private String        type;
    private String        ancienPoste;
    private String        nouveauPoste;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate     dateSouhaitee;
    private String        raison;
    private StatutDemande statut;
    private String        commentaireRH;
    private String        traitePar;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateTraitement;
    private String        mobiliteCarriereId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private String        createdBy;

}
