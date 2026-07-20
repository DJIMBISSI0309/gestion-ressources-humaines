package com.hrm.ecorh.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Structure uniformisée de toutes les réponses d'erreur de l'API.
 */
@Data
@Builder
public class ApiError {

    private int status;
    private String error;
    private String message;
    private String path;

    /** Détail des erreurs de validation champ par champ. */
    private List<FieldError> fieldErrors;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    @Data
    @Builder
    public static class FieldError {
        private String field;
        private Object rejectedValue;
        private String message;
    }
}
