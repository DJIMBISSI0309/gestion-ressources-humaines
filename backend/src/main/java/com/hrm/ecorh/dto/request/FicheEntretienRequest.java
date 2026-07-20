package com.hrm.ecorh.dto.request;

import com.hrm.ecorh.entities.DecisionEntretien;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * US-3 : Évaluer un candidat lors de l'entretien.
 * Toutes les notes sont sur 5.
 */
@Data
public class FicheEntretienRequest {

    @NotBlank(message = "Le nom du recruteur est obligatoire")
    @Size(max = 150)
    private String recruteur;

    @Min(1) @Max(5)
    private Integer techniqueEvaluation;

    @Min(1) @Max(5)
    private Integer communicationEvaluation;

    @Min(1) @Max(5)
    private Integer motivationEvaluation;

    @Min(1) @Max(5)
    private Integer preparationEvaluation;

    @Size(max = 1000)
    private String commentaireRecruteur;

    /** Note globale — si null, calculée automatiquement comme moyenne des critères */
    @DecimalMin("0.0") @DecimalMax("5.0")
    private Double note;

    @NotNull(message = "La décision est obligatoire")
    private DecisionEntretien decision;
}
