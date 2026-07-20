package com.hrm.ecorh.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.StatutCandidature;

/**
 * Mise à jour partielle d'une candidature (tous les champs sont optionnels).
 */
@Data
public class UpdateCandidatRequest {

    @Size(max = 100)
    private String nom;

    @Size(max = 100)
    private String prenom;

    @Email(message = "Format d'email invalide")
    private String email;

    @Size(max = 20)
    private String cin;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    @Size(max = 255)
    private String adresse;

    @Pattern(regexp = "^(\\+?[0-9]{8,15})?$", message = "Format de téléphone invalide")
    private String telephone;

    @Size(max = 150)
    private String post;

    @Size(max = 100)
    private String niveauEtude;

    @Size(max = 500)
    private String experience;

    @Size(max = 10)
    private String anneeObtention;

    private StatutCandidature statut;
}
