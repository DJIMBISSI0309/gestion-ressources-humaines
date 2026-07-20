package com.hrm.ecorh.dto.request;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateProfilRequest {
  @Size(min = 2, max = 100)
    private String nom;

    @Size(min = 2, max = 100)
    private String prenom;

    @Size(max = 20)
    private String cin;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    @Size(max = 255)
    private String adresse;

    @Pattern(regexp = "^(\\+?[0-9]{8,15})?$",
             message = "Format de téléphone invalide")
    private String telephone;
}
