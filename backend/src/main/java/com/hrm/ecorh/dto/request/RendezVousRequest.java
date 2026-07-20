package com.hrm.ecorh.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.TypeEntretien;

/**
 * US-2 : Planifier un rendez-vous d'entretien.
 */
@Data
public class RendezVousRequest {

    @NotNull(message = "La date de l'entretien est obligatoire")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Future(message = "La date de l'entretien doit être dans le futur")
    private LocalDate date;

    @NotNull(message = "L'heure de l'entretien est obligatoire")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime heure;

    @NotNull(message = "Le type d'entretien est obligatoire")
    private TypeEntretien typeEntretien;

    @Size(max = 500)
    private String notes;

    @Size(max = 300)
    private String lieu;

    @Min(value = 15,  message = "La durée minimale est de 15 minutes")
    @Max(value = 480, message = "La durée maximale est de 480 minutes (8h)")
    private Integer dureeMinutes;
}
