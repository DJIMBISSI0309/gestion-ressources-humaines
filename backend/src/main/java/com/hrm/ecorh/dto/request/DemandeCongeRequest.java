package com.hrm.ecorh.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.TypeConge;
/**
 * US-3 : Créer une demande de congé pour un employé (Responsable RH).
 * US-4 : Soumettre une demande de congé (Employé).
 */

@Data
public class DemandeCongeRequest {

    @NotNull(message = "La date de début est obligatoire")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @FutureOrPresent(message = "La date de début ne peut pas être dans le passé")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Future(message = "La date de fin doit être dans le futur")
    private LocalDate dateFin;

    @NotNull(message = "Le type de congé est obligatoire")
    private TypeConge typeConge;

    @Size(max = 500)
    private String motif;
}
