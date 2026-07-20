package com.hrm.ecorh.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/**
 * US-1 : Ajouter un jour férié (Responsable RH).
 */
@Data
public class JourFerieRequest {

    @NotBlank(message = "Le libellé est obligatoire")
    @Size(max = 200)
    private String libelle;

    @NotNull(message = "La date est obligatoire")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Size(max = 20)
    private String jour;                  // calculé automatiquement si absent

    @Min(value = 1, message = "Le nombre de jours doit être au moins 1")
    private Integer nombreDeJours = 1;

    @NotBlank(message = "L'année est obligatoire")
    @Pattern(regexp = "\\d{4}", message = "L'année doit être au format YYYY")
    private String annee;

    private Boolean estRecurrent = false;
}
