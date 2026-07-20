package com.hrm.ecorh.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** Ajout / mise à jour d'une compétence */
@Data
public class CompetenceRequest {

    @NotBlank(message = "Le nom de la compétence est obligatoire")
    @Size(max = 150)
    private String nom;

    @Size(max = 50)
    private String niveau;             // Débutant | Intermédiaire | Expert

    @JsonFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "La date d'acquisition ne peut pas être dans le futur")
    private LocalDate dateAcquisition;

}
