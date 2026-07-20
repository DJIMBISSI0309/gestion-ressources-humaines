package com.hrm.ecorh.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/**
 * DTO de création d'un compte Employé (par le Responsable RH).
 */

@Data
public class CreateEmployeRequest {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 100)
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit comporter au moins 8 caractères")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).*$",
        message = "Le mot de passe doit contenir au moins une majuscule, une minuscule et un chiffre"
    )
    private String password;

    @NotBlank(message = "Le matricule est obligatoire")
    @Size(max = 20)
    private String matricule;

    @Size(max = 20)
    private String cin;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    @Size(max = 255)
    private String adresse;

    @Pattern(regexp = "^(\\+?[0-9]{8,15})?$", message = "Format de téléphone invalide")
    private String telephone;

    @NotBlank(message = "Le poste est obligatoire")
    @Size(max = 100)
    private String post;
}
