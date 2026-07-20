package com.hrm.ecorh.dto.request;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class DemandeFormationRequest {
   @NotBlank(message = "Le type de formation est obligatoire")
    @Size(max = 100)
    private String type;

    @Size(max = 500)
    private String description;

    @Size(max = 50)
    private String priorite;        // Haute | Moyenne | Basse

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Future(message = "L'échéance doit être dans le futur")
    private LocalDate echeance;

    @Size(max = 500)
    private String justification;
}
