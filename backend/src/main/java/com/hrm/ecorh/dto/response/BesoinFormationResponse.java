package com.hrm.ecorh.dto.response;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutBesoin;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class BesoinFormationResponse {
    private String id;
    private String type;
    private String description;
    private String priorite;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate echeance;
    private StatutBesoin statut;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
