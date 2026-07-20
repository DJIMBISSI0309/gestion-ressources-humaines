package com.hrm.ecorh.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

/** Définition ou mise à jour du chemin de progression */
@Data
public class CheminProgressionRequest {

    @NotBlank(message = "Le poste souhaité est obligatoire")
    @Size(max = 150)
    private String posteSouhaite;

    @Min(value = 1, message = "Le délai estimé doit être d'au moins 1 mois")
    @Max(value = 120, message = "Le délai estimé ne peut pas dépasser 120 mois")
    private Integer delaiEstime;      // en mois

    private List<@NotBlank @Size(max = 150) String> competencesRequises;
}
