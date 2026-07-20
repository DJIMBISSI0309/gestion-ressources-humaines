package com.hrm.ecorh.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutBesoin;

/** Ajout / mise à jour d'un besoin de formation */
@Data
public class BesoinFormationRequest {

    @NotBlank(message = "Le type de formation est obligatoire")
    @Size(max = 100)
    private String type;

    @Size(max = 500)
    private String description;

    @Size(max = 50)
    private String priorite;          // Haute | Moyenne | Basse

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Future(message = "L'échéance doit être dans le futur")
    private LocalDate echeance;

    private StatutBesoin statut;
}
