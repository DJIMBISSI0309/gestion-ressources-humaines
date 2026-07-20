package com.hrm.ecorh.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeResponse {

    // Champs hérités de User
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

    // Champs spécifiques à Employe
    private String matricule;
    private String cin;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateNaissance;

    private String adresse;
    private String telephone;
    private String post;
    private String photoUrl;
}
