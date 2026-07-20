package com.hrm.ecorh.dto.response;

import lombok.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.DecisionEntretien;

@Data
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class FicheEntretienResponse {
    private String id;
    private String recruteur;
    private Integer techniqueEvaluation;
    private Integer communicationEvaluation;
    private Integer motivationEvaluation;
    private Integer preparationEvaluation;
    private String  commentaireRecruteur;
    private Double  note;
    private DecisionEntretien decision;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private String createdBy;
}
