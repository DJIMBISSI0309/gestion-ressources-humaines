package com.hrm.ecorh.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** Création / mise à jour du poste actuel d'un employé */
@Data
public class PosteActuelRequest {

    @NotBlank(message = "Le titre du poste est obligatoire")
    @Size(max = 150)
    private String titre;

    @Size(max = 100)
    private String departement;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "La date de début ne peut pas être dans le futur")
    private LocalDate dateDebut;

    @Size(max = 50)
    private String niveau;

}
