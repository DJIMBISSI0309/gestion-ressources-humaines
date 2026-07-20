package com.hrm.ecorh.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutObjectif;

/** Ajout / mise à jour d'un objectif dans le plan de carrière */
@Data
public class ObjectifRequest {

    @NotBlank(message = "La description de l'objectif est obligatoire")
    @Size(max = 500)
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Future(message = "L'échéance doit être dans le futur")
    private LocalDate echeance;

    private StatutObjectif statut;
}
