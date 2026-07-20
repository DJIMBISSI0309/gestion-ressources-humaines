package com.hrm.ecorh.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutRendezVous;
import com.hrm.ecorh.entities.TypeEntretien;

/**
 * Mise à jour d'un rendez-vous (report, annulation, confirmation…).
 */
@Data
public class UpdateRendezVousRequest {

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Future(message = "La nouvelle date doit être dans le futur")
    private LocalDate date;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime heure;

    private TypeEntretien typeEntretien;

    private StatutRendezVous statut;

    @Size(max = 500)
    private String notes;

    @Size(max = 300)
    private String lieu;

    @Min(15) @Max(480)
    private Integer dureeMinutes;
}
