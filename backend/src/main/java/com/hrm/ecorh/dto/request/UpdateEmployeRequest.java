package com.hrm.ecorh.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateEmployeRequest {

    @Size(min = 2, max = 100)
    private String nom;

    @Size(min = 2, max = 100)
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

    @Size(max = 100)
    private String post;
}
