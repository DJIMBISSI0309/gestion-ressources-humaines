package com.hrm.ecorh.dto.request;

import jakarta.validation.constraints.*;
import com.hrm.ecorh.entities.EtatConge;

import lombok.Data;

/**
 * US-2 : Valider ou refuser une demande de congé (Responsable RH).
 * L'état doit être APPROUVE ou REFUSE uniquement.
 */
@Data
public class DecisionDemandeRequest {

    @NotNull(message = "La décision est obligatoire")
    private EtatConge decision;    // APPROUVE ou REFUSE

    @Size(max = 500)
    private String commentaireRH;
}
