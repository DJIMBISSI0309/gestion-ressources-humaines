package com.hrm.ecorh.dto.response;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.EtatConge;
import com.hrm.ecorh.entities.TypeConge;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
// import com.fasterxml.jackson.annotation.JsonFormat;

@Data
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class CongeResponse {
    private String    id;
    private String    employeId;
    private String    employeMatricule;
    private String    employeNomComplet;
    private String    demandeCongeId;     // null si congé créé directement
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateDebut;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateFin;
    private Integer   nombreJours;
    private TypeConge typeConge;
    private EtatConge etatConge;
    private Boolean   isActive;
    private String    motif;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private String createdBy;
}


