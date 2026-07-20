package com.hrm.ecorh.dto.request;

import jakarta.validation.Valid;
import lombok.Data;

/**
 * Mise à jour globale d'une carrière (US-7 : modifier une carrière pour un employé).
 * Tous les champs sont optionnels : seuls les champs non-null sont appliqués.
 */
@Data
public class UpdateCarriereRequest {

    @Valid
    private PosteActuelRequest posteActuel;

    @Valid
    private CheminProgressionRequest cheminProgression;
}

