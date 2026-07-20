package com.hrm.ecorh.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import java.time.LocalDate;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class PosteActuelResponse {
    private String id;
    private String titre;
    private String departement;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateDebut;
    private String niveau;
}
