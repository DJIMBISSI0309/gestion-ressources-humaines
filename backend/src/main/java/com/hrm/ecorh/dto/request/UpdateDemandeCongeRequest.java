package com.hrm.ecorh.dto.request;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.TypeConge;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/**
 * US-4 : Modifier une demande de congé (Responsable RH).
 * Tous les champs sont optionnels — seuls les champs non-null sont appliqués.
 */
@Data
public class UpdateDemandeCongeRequest {

    @JsonFormat(pattern = "yyyy-MM-dd")
    @FutureOrPresent(message = "La date de début ne peut pas être dans le passé")
    private LocalDate dateDebut;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Future(message = "La date de fin doit être dans le futur")
    private LocalDate dateFin;

    private TypeConge typeConge;

    @Size(max = 500)
    private String motif;
}
