package com.hrm.ecorh.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * Vue complète d'une carrière — retournée par GET /carrieres/{employeId}.
 */
@Data
 @Builder 
 @NoArgsConstructor 
 @AllArgsConstructor
public class CarriereResponse {

    private String id;
    private String employeId;
    private String employeNomComplet;    // prénom + nom (dénormalisé pour l'UI)

    private PosteActuelResponse posteActuel;

    private List<CompetenceResponse>     competences;
    private List<BesoinFormationResponse> besoinsFormation;
    private List<MobiliteResponse>        mobilites;

    private PlanCarriereResponse planCarriere;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private String createdBy;
    private String updatedBy;
}
