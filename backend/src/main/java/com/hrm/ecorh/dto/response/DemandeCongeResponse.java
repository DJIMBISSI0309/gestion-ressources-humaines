package com.hrm.ecorh.dto.response;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.EtatConge;
import com.hrm.ecorh.entities.TypeConge;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class DemandeCongeResponse {
    private String    id;
    private String    employeId;
    private String    employeMatricule;
    private String    employeNomComplet;
    private String    responsableRHId;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateDebut;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateFin;
    private Integer   nombreJours;
    private TypeConge typeConge;
    private EtatConge etatConge;
    private String    motif;
    private String    commentaireRH;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateTraitement;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}

