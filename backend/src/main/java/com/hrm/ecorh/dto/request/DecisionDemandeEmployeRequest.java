package com.hrm.ecorh.dto.request;

import com.hrm.ecorh.entities.StatutDemande;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class DecisionDemandeEmployeRequest {

    @NotNull(message = "La décision est obligatoire")
    private StatutDemande decision;     // APPROUVEE ou REFUSEE

    @Size(max = 500)
    private String commentaireRH;
}
