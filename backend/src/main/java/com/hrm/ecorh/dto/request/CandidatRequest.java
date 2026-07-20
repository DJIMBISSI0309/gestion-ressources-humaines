package com.hrm.ecorh.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/**
 * US-1 : Créer / soumettre une candidature (sans documents — upload séparé).
 */
@Data
public class CandidatRequest {

    @NotBlank(message = "Le matricule est obligatoire")
    @Size(max = 20)
    private String matricule;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 100)
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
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

    @NotBlank(message = "Le poste sollicité est obligatoire")
    @Size(max = 150)
    private String post;

    @Size(max = 100)
    private String niveauEtude;

    @Size(max = 500)
    private String experience;

    @Size(max = 10)
    private String anneeObtention;
}
