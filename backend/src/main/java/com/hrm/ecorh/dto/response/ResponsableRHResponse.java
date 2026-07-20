package com.hrm.ecorh.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO de réponse pour un Responsable RH.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponsableRHResponse {

    private String id;
    private String nom;
    private String prenom;
    private String email;
    private String role;
    private Boolean isActive;
    private Boolean connecte;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private String createdBy;
}
