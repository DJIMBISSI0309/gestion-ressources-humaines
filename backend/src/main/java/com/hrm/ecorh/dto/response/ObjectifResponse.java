package com.hrm.ecorh.dto.response;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutObjectif;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class ObjectifResponse {
    private String id;
    private String description;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate echeance;
    private StatutObjectif statut;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
