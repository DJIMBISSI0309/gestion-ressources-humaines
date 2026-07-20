package com.hrm.ecorh.dto.response;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class JourFerieResponse {
    private String  id;
    private String  libelle;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    private String  jour;
    private Integer nombreDeJours;
    private String  annee;
    private Boolean estRecurrent;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private String createdBy;
}
