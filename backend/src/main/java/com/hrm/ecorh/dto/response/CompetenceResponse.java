package com.hrm.ecorh.dto.response;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class CompetenceResponse {
    private String id;
    private String nom;
    private String niveau;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateAcquisition;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
