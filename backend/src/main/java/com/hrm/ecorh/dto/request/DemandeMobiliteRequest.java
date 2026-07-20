package com.hrm.ecorh.dto.request;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class DemandeMobiliteRequest {
    @NotBlank(message = "Le type de mobilité est obligatoire")
    @Size(max = 80)
    private String type;             // Promotion | Mutation | Reconversion

    @Size(max = 150)
    private String ancienPoste;

    @NotBlank(message = "Le nouveau poste souhaité est obligatoire")
    @Size(max = 150)
    private String nouveauPoste;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Future(message = "La date souhaitée doit être dans le futur")
    private LocalDate dateSouhaitee;

    @Size(max = 500)
    private String raison;
}
