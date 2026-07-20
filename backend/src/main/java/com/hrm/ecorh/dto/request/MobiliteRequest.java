package com.hrm.ecorh.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** Ajout d'une mobilité interne */
@Data
public class MobiliteRequest {

    @NotBlank(message = "Le type de mobilité est obligatoire")
    @Size(max = 80)
    private String type;              // Promotion | Mutation | Reconversion

    @Size(max = 150)
    private String ancienPoste;

    @NotBlank(message = "Le nouveau poste est obligatoire")
    @Size(max = 150)
    private String nouveauPoste;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "La date de mobilité est obligatoire")
    private LocalDate date;

    @Size(max = 500)
    private String raison;
}