package com.hrm.ecorh.dto.response;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutRendezVous;
import com.hrm.ecorh.entities.TypeEntretien;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class RendezVousResponse {
    private String id;
    private String candidatId;
    private String candidatNomComplet;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    @JsonFormat(pattern = "HH:mm")
    private LocalTime heure;
    private TypeEntretien    typeEntretien;
    private StatutRendezVous statut;
    private String  notes;
    private String  lieu;
    private Integer dureeMinutes;
    private Boolean isActive;
    private FicheEntretienResponse ficheEntretien;   // null si pas encore évalué
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private String createdBy;
}
